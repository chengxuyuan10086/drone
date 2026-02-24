package com.yukong.droneproductservice.pojo.vo;

import com.yukong.droneproductservice.pojo.entity.DroneSku;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class ProductVO {
    private Long id;
    private String name;
    private String typeNumber;
    private String title;
    private String description;
    private BigDecimal listPrice;
    private Integer stock;
    private String unit;
    private Long brandId;
    private String brandName;
    private String brandDescription; // 品牌描述
    private String brandWebsite; // 品牌官网
    private Long categoryId;
    private String categoryName;
    private String pictures;
    private String videoUrl;
    private String keywords;
    private String tags;
    private Integer sales;
    private Integer commentCount;
    private Integer positiveCommentCount;
    private Integer sort;
    private Integer isPublished;
    private Integer isNewArrival;
    private Integer isRecommend;
    private Date createTime;
    private Date updateTime;
    
    // SKU列表
    private List<DroneSku> skuList;
}