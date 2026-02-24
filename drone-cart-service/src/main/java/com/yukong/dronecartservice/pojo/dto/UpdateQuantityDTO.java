package com.yukong.dronecartservice.pojo.dto;

import lombok.Data;

@Data
public class UpdateQuantityDTO {
    private Long userId;
    private Integer quantity;
}