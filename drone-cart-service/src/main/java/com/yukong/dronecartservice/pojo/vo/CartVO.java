package com.yukong.dronecartservice.pojo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class CartVO {
    /** 购物车项ID */
    private Long id;
    
    /** 用户ID */
    private Long userId;
    
    /** 商品 ID */
    private Long productId;
    
    /** SKU ID (兼容CartItemDTO) */
    private Long skuId;
    
    /** 商品数量 */
    private Integer quantity;
    
    /** 是否选中(1:是 0:否) */
    private Integer selected;
    
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
    
    /** 商品名称 */
    private String productName;
    
    /** 商品价格 */
    private BigDecimal price;
    
    /** 商品图片 */
    private String productImage;
}