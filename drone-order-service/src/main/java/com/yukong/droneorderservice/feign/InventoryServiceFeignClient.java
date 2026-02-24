package com.yukong.droneorderservice.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "drone-inventory-service")
public interface InventoryServiceFeignClient {
    
    @GetMapping("/inventory/check/{skuId}")
    Boolean checkInventory(@PathVariable("skuId") Long skuId, @RequestParam("quantity") Integer quantity);
    
    @PutMapping("/inventory/deduct/{skuId}")
    Boolean deductInventory(@PathVariable("skuId") Long skuId, @RequestParam("quantity") Integer quantity);
}