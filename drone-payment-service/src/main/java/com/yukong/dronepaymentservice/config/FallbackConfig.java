package com.yukong.dronepaymentservice.config;

import com.yukong.dronecommon.dto.ApiResponse;
import com.yukong.dronepaymentservice.feign.OrderServiceFeignClient;
import org.springframework.stereotype.Component;

/**
 * 降级配置类
 * 用于处理Feign客户端调用失败时的降级逻辑
 */
@Component
public class FallbackConfig implements OrderServiceFeignClient {

    @Override
    public ApiResponse<String> handlePaymentSuccess(Long orderId, String transactionId) {
        // 降级处理逻辑
        return ApiResponse.error("调用订单服务失败，请稍后重试");
    }
}
