package com.bkbits.core.exception;

import lombok.Getter;

/**
 * 服务异常，跑出api结果
 */
public class ServiceException extends RuntimeException {
    @Getter
    private final int code;

    public ServiceException() {
        this(699, "未知错误");
    }

    public ServiceException(int code) {
        this(code, "未知错误");
    }

    public ServiceException(String message) {
        this(699, message);
    }

    public ServiceException(int code, String message) {
        super(message);
        this.code = code;
    }
}
