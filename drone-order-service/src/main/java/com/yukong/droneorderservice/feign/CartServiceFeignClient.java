package com.yukong.droneorderservice.feign;

import com.yukong.dronecommon.dto.CartItemDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "drone-cart-service")
public interface CartServiceFeignClient {
    
    @GetMapping("/carts/items/{userId}")
    List<CartItemDTO> getCartItemsByUserId(@PathVariable("userId") Long userId);
}