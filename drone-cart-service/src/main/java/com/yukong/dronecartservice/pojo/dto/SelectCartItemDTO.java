package com.yukong.dronecartservice.pojo.dto;

import lombok.Data;

@Data
public class SelectCartItemDTO {
    private Long userId;
    private Integer selected;
}