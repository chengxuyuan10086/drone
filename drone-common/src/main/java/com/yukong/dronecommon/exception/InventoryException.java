package com.yukong.dronecommon.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 库存相关业务异常
 */
@EqualsAndHashCode(callSuper = true)
public class InventoryException extends BusinessException {
    
    // 库存不足
    public static final int INSUFFICIENT_STOCK = 6001;
    
    // SKU不存在
    public static final int SKU_NOT_FOUND = 6002;
    
    // 库存锁定失败
    public static final int STOCK_LOCK_FAILED = 6003;
    
    public InventoryException(String message) {
        super(INSUFFICIENT_STOCK, message);
    }

    public InventoryException(int code, String message) {
        super(code, message);
    }
    
    public InventoryException(int code, String message, Throwable cause) {
        super(code, message, cause);
    }
}