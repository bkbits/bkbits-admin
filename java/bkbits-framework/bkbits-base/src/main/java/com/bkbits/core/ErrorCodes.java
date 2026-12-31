package com.bkbits.core;

public interface ErrorCodes {

    /**
     * 默认成功状态码
     */
    int CODE_SUCCESS = 0;

    /**
     * 默认失败状态码
     */
    int CODE_FAILURE = 699;


    /**
     * 内部错误
     */
    int CODE_INTERNAL_ERROR = 500;


    /**
     * 非法的参数
     */
    int CODE_ILLEGAL_PARAM = 400;


    /**
     * 参数错误
     */
    int HTTP_BAD_REQUEST = 400;

    /**
     * 未授权，令牌过期或者没有登录
     */
    int HTTP_UNAUTHORIZED = 401;

    /**
     * 权限被拒绝
     */
    int HTTP_FORBIDDEN = 403;

    /**
     * 找不到资源
     */
    int HTTP_NOT_FOUND = 404;

    /**
     * 函数不允许
     */
    int HTTP_METHOD_NOT_ALLOWED = 405;

    /**
     * 内部服务错误
     */
    int HTTP_INTERNAL_ERROR = 500;
}
