package com.yukong.dronecommon.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class BusinessException extends RuntimeException {
    private int code;
    private String message;

    public BusinessException(String message) {
        super(message);
        this.code = 500;
        this.message = message;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }
    
    public BusinessException(int code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.message = message;
    }
    
    // 通用业务异常错误码
    public static final int GENERAL_ERROR = 500;
    public static final int VALIDATION_ERROR = 400;
    public static final int NOT_FOUND = 404;
    public static final int FORBIDDEN = 403;
    public static final int UNAUTHORIZED = 401;
}