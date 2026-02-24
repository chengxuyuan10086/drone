package com.yukong.dronecommon.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户相关业务异常
 */
@EqualsAndHashCode(callSuper = true)
public class UserException extends BusinessException {
    
    // 用户不存在
    public static final int USER_NOT_FOUND = 4001;
    
    // 用户名已存在
    public static final int USERNAME_EXISTS = 4002;
    
    // 密码错误
    public static final int PASSWORD_ERROR = 4003;
    
    // 未登录
    public static final int NOT_LOGIN = 4004;
    
    // 权限不足
    public static final int PERMISSION_DENIED = 4005;
    
    public UserException(String message) {
        super(USER_NOT_FOUND, message);
    }

    public UserException(int code, String message) {
        super(code, message);
    }
    
    public UserException(int code, String message, Throwable cause) {
        super(code, message, cause);
    }
}