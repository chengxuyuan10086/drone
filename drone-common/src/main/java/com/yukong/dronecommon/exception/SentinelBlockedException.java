package com.yukong.dronecommon.exception;

/**
 * Sentinel限流异常
 */
public class SentinelBlockedException extends RuntimeException {
    
    public SentinelBlockedException(String message) {
        super(message);
    }
    
    public SentinelBlockedException(String message, Throwable cause) {
        super(message, cause);
    }
}