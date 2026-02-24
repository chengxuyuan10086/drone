package com.yukong.dronepaymentservice.feign;

import com.yukong.dronecommon.dto.ApiResponse;
import com.yukong.dronepaymentservice.config.FallbackConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 订单服务Feign客户端
 */
@FeignClient(value = "drone-order-service", fallback = FallbackConfig.class)
public interface OrderServiceFeignClient {
    
    /**
     * 处理支付成功的订单
     *
     * @param orderId 订单ID
     * @param transactionId 交易流水号
     * @return 是否处理成功
     */
    @PutMapping("/orders/payment-success/{orderId}")
    ApiResponse<String> handlePaymentSuccess(@PathVariable("orderId") Long orderId, 
                                           @RequestParam("transactionId") String transactionId);
}