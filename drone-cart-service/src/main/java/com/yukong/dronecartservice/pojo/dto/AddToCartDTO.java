package com.yukong.dronecartservice.pojo.dto;

import lombok.Data;

@Data
public class AddToCartDTO {
    private Long userId;
    private Long productId;
    private Integer quantity;
}