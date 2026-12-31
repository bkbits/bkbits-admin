package com.bkbits.admin.config;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import cn.dev33.satoken.exception.SaTokenException;
import com.bkbits.core.ErrorCodes;
import com.bkbits.core.Result;
import com.bkbits.exception.ExceptionAdvice;
import com.bkbits.exception.annotations.ExceptionHandler;
import com.easy.query.core.exception.*;
import org.noear.solon.annotation.Component;
import org.noear.solon.core.exception.StatusException;
import org.noear.solon.validation.ValidatorException;

/**
 * 异常处理器
 */
@Component
public class BkbitsExceptionAdvice implements ExceptionAdvice {
    @ExceptionHandler(NotLoginException.class)
    public void handleNotLoginException(NotLoginException e) {
        throw new StatusException("未登录或登录状态已过期", ErrorCodes.HTTP_UNAUTHORIZED);
    }

    @ExceptionHandler({
            NotPermissionException.class,
            NotRoleException.class
    })
    public void handleSaForbiddenException(SaTokenException e) {
        throw new StatusException("权限被拒绝", ErrorCodes.HTTP_FORBIDDEN);
    }

    /**
     * easy-query 业务异常：更新/删除影响行数不符、查询不到数据、结果不唯一等，
     * 按业务失败返回异常自带的消息。
     */
    @ExceptionHandler({
            EasyQueryConcurrentException.class,
            EasyQuerySingleNotNullException.class,
            EasyQueryFirstNotNullException.class,
            EasyQueryFindNotNullException.class,
            EasyQueryRequiredException.class,
            EasyQuerySingleMoreElementException.class
    })
    public Result<?> handleEasyQueryBusinessException(EasyQueryException e) {
        String message = e.getMessage();
        return Result.fail(ErrorCodes.CODE_FAILURE, message != null ? message : "操作失败");
    }

    /**
     * 其余 easy-query 异常（SQL 执行失败、属性不存在等）属于服务端错误，
     * 不向客户端暴露细节。
     */
    @ExceptionHandler(EasyQueryException.class)
    public void handleEasyQueryException(EasyQueryException e) {
        throw new StatusException("内部错误", ErrorCodes.HTTP_INTERNAL_ERROR);
    }

    @ExceptionHandler(ValidatorException.class)
    public Result<?> handleValidatorException(ValidatorException e) {
        return Result.fail(ErrorCodes.CODE_ILLEGAL_PARAM, e.getMessage());
    }
}
