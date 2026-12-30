package com.bkbits.exception;

import com.bkbits.core.ErrorCodes;
import com.bkbits.core.Result;
import com.bkbits.core.exception.ServiceException;
import com.bkbits.exception.annotations.ExceptionHandler;
import com.bkbits.util.JsonUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.noear.solon.annotation.Component;
import org.noear.solon.annotation.Inject;
import org.noear.solon.core.exception.StatusException;
import org.noear.solon.core.handle.Context;
import org.noear.solon.core.handle.Filter;
import org.noear.solon.core.handle.FilterChain;

import java.lang.reflect.Method;
import java.util.*;


@Data
@AllArgsConstructor
class AdvicePriority {
    private final ExceptionAdvice controllerAdvice;
    private final Method method;
    private final ExceptionHandler exceptionHandler;

    public int getPriority() {
        return exceptionHandler.priority();
    }
}

/**
 * 全局异常过滤器。
 *
 * <p>位于过滤链最外层，负责三件事：</p>
 * <ul>
 *     <li>将未处理的请求映射为 404；</li>
 *     <li>沿异常 cause 链匹配 {@link ExceptionAdvice} 处理器并渲染结果；</li>
 *     <li>兜底处理 {@link StatusException}、{@link com.bkbits.core.exception.ServiceException} 与未知异常。</li>
 * </ul>
 *
 * <p>{@link StatusException} 输出 HTTP 状态码与纯文本消息；{@link com.bkbits.core.exception.ServiceException}
 * 与未知异常输出 {@link Result} JSON。advice 返回的结果中 400、404、405 使用纯文本正文，
 * 其余状态码输出 JSON。响应一旦开始写出，不再覆盖原有内容。</p>
 *
 * @see ExceptionAdvice
 * @see ExceptionAdviceHandler
 */
@Slf4j
@Component(index = Integer.MIN_VALUE)
public class ExceptionFilter implements Filter {
    // 最外层异常深度为 0，最多向下检查 10 层 cause。
    private static final int MAX_CAUSE_DEPTH = 10;

    // 序列化本身失败时的固定兜底正文，避免再次进入序列化流程。
    private static final String INTERNAL_ERROR_JSON = "{\"ok\":false,\"code\":500,\"message\":\"内部错误\"}";

    private final Map<Class<?>, ExceptionAdviceHandler> handlers;

    /**
     * 扫描容器中全部 {@link ExceptionAdvice}，注册它们的异常处理方法。
     *
     * @param advices 容器中全部异常处理扩展
     */
    public ExceptionFilter(@Inject List<ExceptionAdvice> advices) {
        List<AdvicePriority> adviceQueue = new ArrayList<>();

        // 扫描获取所有函数处理
        for (ExceptionAdvice advice : advices) {
            int before = adviceQueue.size();
            for (Method method : advice.getClass().getMethods()) {
                ExceptionHandler annotation = method.getAnnotation(ExceptionHandler.class);
                if (annotation != null && !method.isBridge() && !method.isSynthetic()) {
                    AdvicePriority advicePriority = new AdvicePriority(
                            advice,
                            method,
                            method.getAnnotation(ExceptionHandler.class)
                    );
                    adviceQueue.add(advicePriority);
                }
                if (adviceQueue.size() > before) {
                    log.info("ExceptionAdvice: {} 扫描到 {} 个异常映射",
                            advice.getClass().getName(),
                            adviceQueue.size() - before);
                }
            }
        }
        // 根据优先级从大到小排序
        adviceQueue.sort(
                Comparator.comparingInt(AdvicePriority::getPriority).reversed()
        );


        Map<Class<?>, ExceptionAdviceHandler> registry = new HashMap<>();
        for (AdvicePriority advicePriority : adviceQueue) {
            register(
                    registry,
                    advicePriority.getControllerAdvice(),
                    advicePriority.getMethod(),
                    advicePriority.getExceptionHandler().value()
            );
        }

        // 对外暴露只读视图，防止运行期修改注册表。
        handlers = Collections.unmodifiableMap(registry);
    }

    /**
     * 校验单个处理方法的签名，并把注解声明的异常类型写入注册表。
     *
     * <p>签名不合法时只记录日志并跳过，不影响应用启动。</p>
     *
     * @param registry 异常类型到处理器的注册表
     * @param advice   处理器所在的扩展实例
     * @param method   标注了 {@link ExceptionHandler} 的方法
     * @param types    注解声明的异常类型
     */
    private static void register(Map<Class<?>, ExceptionAdviceHandler> registry, ExceptionAdvice advice,
                                 Method method, Class<? extends Throwable>[] types) {
        // 处理器创建
        ExceptionAdviceHandler handler = new ExceptionAdviceHandler(advice, method);
        if (types.length == 0) {
            log.error("ExceptionHandler {} 未指定异常类型，已跳过", handler);
            return;
        }
//      // 返回值检查
//        if (!Result.class.isAssignableFrom(method.getReturnType())) {
//            log.error("ExceptionHandler {} 必须返回 Result，实际返回 {}，已跳过",
//                    handler,
//                    method.getReturnType().getName());
//            return;
//        }

        // 参数检查
        Class<?>[] parameters = method.getParameterTypes();
        if (parameters.length > 1) {
            log.error("ExceptionHandler {} 最多接受 1 个异常参数，实际有 {} 个，已跳过", handler, parameters.length);
            return;
        }

        // 逐个类型注册
        for (Class<? extends Throwable> type : types) {
            if (parameters.length == 1 && !parameters[0].isAssignableFrom(type)) {
                log.error("ExceptionHandler {} 的参数 {} 无法接收 {}，已跳过该映射",
                        handler,
                        parameters[0].getName(),
                        type.getName());
                continue;
            }
            ExceptionAdviceHandler existing = registry.putIfAbsent(type, handler);
            if (existing == handler) {
                log.debug("ExceptionHandler {} 已注册异常类型 {}", handler, type.getName());
            } else {
                log.warn("异常类型 {} 重复注册，保留 {}，跳过 {}", type.getName(), existing, handler);
            }
        }
    }

    /**
     * 执行过滤链，并在异常或未处理请求时写出统一响应。
     *
     * @param ctx   当前请求上下文
     * @param chain 后续过滤链
     * @throws Throwable 无法处理的 {@link Error}，继续向上传播
     */
    @Override
    public void doFilter(Context ctx, FilterChain chain) throws Throwable {
        try {
            chain.doFilter(ctx);
            // 请求正常返回但没有任何处理器接管，按资源不存在处理。
            if (!ctx.getHandled()) {
                writeStatus(ctx, ErrorCodes.HTTP_NOT_FOUND, "资源不存在");
            }
        } catch (Throwable failure) {
            log.error("请求 {} \"{}\" 发生错误", ctx.method(), ctx.url(), failure);
            Throwable reThrowable = null;
            try {
                // 先扫描整条 cause 链，确保内层 Error 或中断不会被外层 handler 截获。
                if (!handleException(ctx, failure)) {
                    renderFallback(ctx);
                }
            } catch (Error err) {
                throw err;
            } catch (InterruptedException cancelled) {
                Thread.currentThread().interrupt();
                writeStatus(ctx, 499, "请求被取消");
            } catch (Throwable throwable) {
                renderFallback(ctx);
            }
        }
    }

    /**
     * 由外到内进行异常处理
     *
     * @param context 上下文
     * @param failure 异常或错误
     */
    private boolean handleException(Context context, Throwable failure) throws Throwable {
        CycleDetector<Throwable> detector = new CycleDetector<>();
        Throwable cause = failure;

        List<Throwable> causeStack = new ArrayList<>();

        do {
            // 检查循环引用
            if (detector.visitBegin(cause)) {
                break;
            }

            causeStack.add(cause);
            if (cause instanceof InterruptedException ||
                    cause instanceof Error) {
                throw cause;
            }

            if (cause instanceof ServiceException serviceException) {
                writeJson(context, Result.fail(serviceException.getCode(), serviceException.getMessage()));
                return true;
            }
            if (cause instanceof StatusException statusException) {
                writeStatus(context, statusException.getCode(), statusException.getMessage());
                return true;
            }

        } while ((cause = cause.getCause()) != null);

        //递归父类查询处理器
        ExceptionAdviceHandler handler = null;
        while (!causeStack.isEmpty() && handler == null) {
            cause = causeStack.removeLast();
            Class<?> causeClass = cause.getClass();
            do {
                if ((handler = handlers.get(cause.getClass())) != null) {
                    break;
                }
            } while ((causeClass = causeClass.getSuperclass()) != null && Throwable.class.isAssignableFrom(causeClass));
        }

        if (handler != null) {
            try {
                Result<?> result = handler.handle(cause);
                renderResult(context, result);
            } catch (StatusException statusException) {
                writeStatus(context, statusException.getCode(), statusException.getMessage());
            } catch (ServiceException serviceException) {
                writeJson(context, Result.fail(serviceException.getCode(), serviceException.getMessage()));
            }
            return true;
        }

        return false;
    }

    /**
     * 内置兜底处理：{@link StatusException} 输出 HTTP 状态码与纯文本消息，
     * {@link com.bkbits.core.exception.ServiceException} 输出 {@link Result} JSON，其余异常输出内部错误 JSON。
     *
     * @param ctx 当前请求上下文
     */
    private void renderFallback(Context ctx) {
        ctx.outputAsJson(INTERNAL_ERROR_JSON);
    }

    /**
     * 从异常类开始向上查找最近的已注册处理器。
     *
     * @param cause 待匹配的异常
     * @return 匹配的处理器，未注册时返回 {@code null}
     */
    private ExceptionAdviceHandler findHandler(Throwable cause) {
        for (Class<?> type = cause.getClass(); type != Object.class; type = type.getSuperclass()) {
            ExceptionAdviceHandler handler = handlers.get(type);
            if (handler != null) {
                return handler;
            }
        }
        return null;
    }


    /**
     * 判断响应是否已经开始写出，此时不能再修改状态码或正文。
     *
     * @param ctx 当前请求上下文
     * @return 渲染链已执行或响应头已发送时返回 {@code true}
     */
    private static boolean responseStarted(Context ctx) {
        return ctx.getRendered() || ctx.isHeadersSent();
    }

    /**
     * 以纯文本正文写出状态码，响应已开始时跳过。
     *
     * @param ctx     当前请求上下文
     * @param code    HTTP 状态码
     * @param message 响应正文
     */
    private static void writeStatus(Context ctx, int code, String message) {
        if (!responseStarted(ctx)) {
            ctx.status(code, message);
            ctx.setHandled(true);
        }
    }

    /**
     * 渲染 advice 返回的结果：400、404、405 输出纯文本，其余输出 JSON。
     *
     * @param ctx    当前请求上下文
     * @param result 待输出的结果
     * @throws InterruptedException 序列化过程中出现中断
     */
    private static void renderResult(Context ctx, Result<?> result) throws InterruptedException {
        switch (result.getCode()) {
            case ErrorCodes.HTTP_BAD_REQUEST, ErrorCodes.HTTP_NOT_FOUND, ErrorCodes.HTTP_METHOD_NOT_ALLOWED ->
                    writeStatus(ctx, result.getCode(), result.getMessage());
            default -> writeJson(ctx, result);
        }
    }

    /**
     * 以 JSON 正文写出结果，响应已开始时跳过。
     *
     * @param ctx    当前请求上下文
     * @param result 待输出的结果
     * @throws InterruptedException 序列化过程中出现中断
     */
    private static void writeJson(Context ctx, Result<?> result) throws InterruptedException {
        if (responseStarted(ctx)) {
            return;
        }
        String json;
        try {
            json = JsonUtil.stringify(result);
        } catch (Exception serializationFailure) {
            log.error("异常结果序列化失败，结果码 {}", result.getCode(), serializationFailure);
            json = INTERNAL_ERROR_JSON;
        }
        // 输出失败可能已经写入部分正文，不在此处重试。
        if (!responseStarted(ctx)) {
            ctx.outputAsJson(json);
            ctx.setHandled(true);
        }
    }
}
