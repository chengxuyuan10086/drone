package com.yukong.droneorderservice.feign;

import com.yukong.dronecommon.dto.ApiResponse;
import com.yukong.droneorderservice.config.FallbackConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * 支付服务Feign客户端
 */
@FeignClient(value = "drone-payment-service", fallback = FallbackConfig.class)
public interface PaymentServiceFeignClient {
    
    /**
     * 根据订单ID获取支付信息
     * 
     * @param orderId 订单ID
     * @return 支付信息
     */
    @GetMapping("/payments/order/{orderId}")
    ApiResponse<Object> getPaymentByOrder(@PathVariable("orderId") Long orderId);
    
    /**
     * 更新订单状态（由支付服务调用）
     * 
     * @param paymentId 支付ID
     * @param status 支付状态
     * @return 是否更新成功
     */
    @PutMapping("/orders/update-by-payment/{paymentId}")
    ApiResponse<Boolean> updateOrderStatusByPayment(@PathVariable("paymentId") Long paymentId, 
                                                   @RequestParam("status") Integer status);
                                                   
    /**
     * 根据支付ID获取支付信息
     * 
     * @param paymentId 支付ID
     * @return 支付信息
     */
    @GetMapping("/payments/{paymentId}")
    ApiResponse<Object> getPaymentById(@PathVariable("paymentId") Long paymentId);
}