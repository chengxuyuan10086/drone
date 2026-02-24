package com.yukong.dronecommon.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 订单相关业务异常
 */
@EqualsAndHashCode(callSuper = true)
public class OrderException extends BusinessException {
    
    // 订单不存在
    public static final int ORDER_NOT_FOUND = 5001;
    
    // 订单状态错误
    public static final int ORDER_STATUS_ERROR = 5002;
    
    // 订单已取消
    public static final int ORDER_CANCELLED = 5003;
    
    // 订单已支付
    public static final int ORDER_PAID = 5004;
    
    // 订单已发货
    public static final int ORDER_SHIPPED = 5005;
    
    // 权限不足
    public static final int PERMISSION_DENIED = 4005;
    
    public OrderException(String message) {
        super(ORDER_NOT_FOUND, message);
    }

    public OrderException(int code, String message) {
        super(code, message);
    }
    
    public OrderException(int code, String message, Throwable cause) {
        super(code, message, cause);
    }
}