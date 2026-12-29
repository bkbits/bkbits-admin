package com.bkbits.admin.config;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import cn.dev33.satoken.exception.SaTokenException;
import com.bkbits.core.ErrorCodes;
import com.bkbits.exception.ExceptionAdvice;
import com.bkbits.exception.annotations.ExceptionHandler;
import org.noear.solon.annotation.Component;
import org.noear.solon.core.exception.StatusException;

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
}
