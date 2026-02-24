package com.yukong.droneorderservice.config;

import com.yukong.dronecommon.dto.ApiResponse;
import com.yukong.droneorderservice.feign.PaymentServiceFeignClient;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * PaymentServiceFeignClient的降级处理工厂
 */
@Component
public class FallbackConfig implements FallbackFactory<PaymentServiceFeignClient> {
    
    @Override
    public PaymentServiceFeignClient create(Throwable cause) {
        // 记录异常信息
        System.err.println("PaymentServiceFeignClient调用失败，异常信息：" + cause.getMessage());
        return new PaymentServiceFeignClient() {
            
            @Override
            public ApiResponse<Object> getPaymentByOrder(Long orderId) {
                System.err.println("getPaymentByOrder调用失败，orderId: " + orderId);
                return ApiResponse.error("获取支付信息失败，服务不可用");
            }

            @Override
            public ApiResponse<Boolean> updateOrderStatusByPayment(Long paymentId, Integer status) {
                System.err.println("updateOrderStatusByPayment调用失败，paymentId: " + paymentId + ", status: " + status);
                return ApiResponse.error("更新订单状态失败，服务不可用");
            }
            
            @Override
            public ApiResponse<Object> getPaymentById(Long paymentId) {
                System.err.println("getPaymentById调用失败，paymentId: " + paymentId);
                return ApiResponse.error("获取支付信息失败，服务不可用");
            }
        };
    }
}