package com.yukong.dronegatewayservice.controller;

import com.yukong.dronecommon.dto.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 网关熔断 fallback 控制器
 * 处理服务熔断时的降级逻辑
 */
@RestController
@RequestMapping
public class FallbackController {

    private static final Logger logger = LoggerFactory.getLogger(FallbackController.class);

    /**
     * 全局 fallback 处理
     * @return 统一响应格式
     */
    @GetMapping("/fallback")
    public ApiResponse<String> fallback() {
        logger.warn("服务熔断，执行 fallback 逻辑");
        return ApiResponse.error(503, "服务暂时不可用，请稍后再试");
    }

    /**
     * 用户服务 fallback 处理
     * @return 统一响应格式
     */
    @GetMapping("/fallback/users")
    public ApiResponse<String> userServiceFallback() {
        logger.warn("用户服务熔断，执行 fallback 逻辑");
        return ApiResponse.error(503, "用户服务暂时不可用，请稍后再试");
    }

    /**
     * 商品服务 fallback 处理
     * @return 统一响应格式
     */
    @GetMapping("/fallback/products")
    public ApiResponse<String> productServiceFallback() {
        logger.warn("商品服务熔断，执行 fallback 逻辑");
        return ApiResponse.error(503, "商品服务暂时不可用，请稍后再试");
    }

    /**
     * 订单服务 fallback 处理
     * @return 统一响应格式
     */
    @GetMapping("/fallback/orders")
    public ApiResponse<String> orderServiceFallback() {
        logger.warn("订单服务熔断，执行 fallback 逻辑");
        return ApiResponse.error(503, "订单服务暂时不可用，请稍后再试");
    }

    /**
     * 支付服务 fallback 处理
     * @return 统一响应格式
     */
    @GetMapping("/fallback/payments")
    public ApiResponse<String> paymentServiceFallback() {
        logger.warn("支付服务熔断，执行 fallback 逻辑");
        return ApiResponse.error(503, "支付服务暂时不可用，请稍后再试");
    }
}
