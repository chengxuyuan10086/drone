package com.yukong.dronecommon.handler;

import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.yukong.dronecommon.dto.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;

/**
 * Sentinel 限流降级处理器
 */
public class SentinelBlockHandler {
    
    private static final Logger log = LoggerFactory.getLogger(SentinelBlockHandler.class);
    
    /**
     * 限流处理方法
     * @param ex BlockException
     * @return 限流响应
     */
    public static ResponseEntity<ApiResponse<String>> handleBlockException(BlockException ex) {
        return ResponseEntity.ok(ApiResponse.error("请求过于频繁，请稍后再试"));
    }
    
    /**
     * 熔断处理方法
     * @param ex BlockException
     * @return 熔断响应
     */
    public static ApiResponse<String> handleDegradeException(BlockException ex) {
        log.warn("触发熔断规则: {}", ex.getMessage());
        return ApiResponse.error(503, "服务暂时不可用，请稍后再试");
    }
}