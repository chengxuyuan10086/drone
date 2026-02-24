package com.yukong.droneorderservice.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单表实体类
 */
@Data
@TableName("drone_order")
public class DroneOrder implements Serializable {

    
    /** 订单ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** 订单编号 */
    @TableField("order_no")
    private String orderNo;
    
    /** 用户ID */
    @TableField("user_id")
    private Long userId;
    
    /** 订单总金额 */
    @TableField("total_amount")
    private BigDecimal totalAmount;
    
    /** 实付金额 */
    @TableField("payment_amount")
    private BigDecimal paymentAmount;
    
    /** 优惠金额 */
    @TableField("discount_amount")
    private BigDecimal discountAmount;
    
    /** 运费 */
    @TableField("shipping_fee")
    private BigDecimal shippingFee;
    
    /** 支付方式(1:支付宝 2:微信 3:银联) */
    @TableField("payment_type")
    private Integer paymentType;
    
    /** 订单状态(0:待支付 1:已支付待发货 2:已发货 3:已完成 4:已取消 5:已退款) */
    @TableField("status")
    private Integer status;
    
    /** 收货地址 */
    @TableField("shipping_address")
    private String shippingAddress;
    
    /** 收货人 */
    @TableField("consignee")
    private String consignee;
    
    /** 联系电话 */
    @TableField("phone")
    private String phone;
    
    /** 订单备注 */
    @TableField("note")
    private String note;
    
    /** 支付时间 */
    @TableField("payment_time")
    private Date paymentTime;
    
    /** 发货时间 */
    @TableField("shipping_time")
    private Date shippingTime;
    
    /** 完成时间 */
    @TableField("complete_time")
    private Date completeTime;
    
    /** 创建时间 */
    @TableField("create_time")
    private Date createTime;
    
    /** 更新时间 */
    @TableField("update_time")
    private Date updateTime;
}