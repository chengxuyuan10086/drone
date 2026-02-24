package com.yukong.dronecartservice.feign;

import com.yukong.dronecommon.dto.ProductDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "drone-product-service")
public interface ProductServiceFeignClient {
    
    @GetMapping("/products/internal/{id}")
    ProductDTO getProductById(@PathVariable("id") Long id);
}