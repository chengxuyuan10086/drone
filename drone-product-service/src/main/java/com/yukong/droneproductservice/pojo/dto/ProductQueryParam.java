package com.yukong.droneproductservice.pojo.dto;

import lombok.Data;

@Data
public class ProductQueryParam {
    private String keyword;
    private Long categoryId;
    private Long brandId;
    private Integer page = 1;
    private Integer size = 10;
    private String sortBy = "sales";
    private Boolean isAsc = false;
}