package com.yukong.dronefavoriteservice.client;

import com.yukong.dronecommon.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "drone-product-service")
public interface ProductFeignClient {
    
    @GetMapping("/products/{productId}")
    ApiResponse<Object> getProductById(@PathVariable("productId") Long productId);
}