package com.yukong.dronereviewservice.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "drone-order-service")
public interface OrderServiceFeignClient {
    
    @GetMapping("/orders/{orderId}")
    Object getOrderById(@PathVariable("orderId") Long orderId);
}