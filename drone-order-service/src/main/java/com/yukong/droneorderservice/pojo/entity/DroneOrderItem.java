package com.yukong.droneorderservice.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单明细表实体类
 */
@Data
@TableName("drone_order_item")
public class DroneOrderItem implements Serializable {

    
    /** 订单明细ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** 订单ID */
    @TableField("order_id")
    private Long orderId;
    
    /** 订单编号 */
    @TableField("order_no")
    private String orderNo;
    
    /** 产品ID */
    @TableField("product_id")
    private Long productId;
    
    /** 产品名称 */
    @TableField("product_name")
    private String productName;
    
    /** 产品图片 */
    @TableField("product_image")
    private String productImage;
    
    /** 产品类型(1:无人机 2:配件) */
    @TableField("product_type")
    private Integer productType;
    
    /** 规格属性(JSON格式) */
    @TableField("product_spec")
    private String productSpec;
    
    /** 单价 */
    @TableField("price")
    private BigDecimal price;
    
    /** 购买数量 */
    @TableField("quantity")
    private Integer quantity;
    
    /** 总价 */
    @TableField("total_price")
    private BigDecimal totalPrice;
    
    /** 创建时间 */
    @TableField("create_time")
    private Date createTime;
    
    /** 更新时间 */
    @TableField("update_time")
    private Date updateTime;
}