package com.yukong.dronepaymentservice.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 支付记录表实体类
 */
@Data
@TableName("drone_payment")
public class DronePayment implements Serializable {

    
    /** 支付ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** 订单ID */
    @TableField("order_id")
    private Long orderId;
    
    /** 订单编号 */
    @TableField("order_no")
    private String orderNo;
    
    /** 用户ID */
    @TableField("user_id")
    private Long userId;
    
    /** 支付方式(1:支付宝 2:微信 3:银联) */
    @TableField("payment_type")
    private Integer paymentType;
    
    /** 第三方交易号 */
    @TableField("transaction_id")
    private String transactionId;
    
    /** 支付金额 */
    @TableField("payment_amount")
    private BigDecimal paymentAmount;
    
    /** 支付状态(0:未支付 1:支付成功 2:支付失败 3:已退款) */
    @TableField("payment_status")
    private Integer paymentStatus;
    
    /** 支付时间 */
    @TableField("payment_time")
    private Date paymentTime;
    
    /** 回调内容 */
    @TableField("callback_content")
    private String callbackContent;
    
    /** 回调时间 */
    @TableField("callback_time")
    private Date callbackTime;
    
    /** 创建时间 */
    @TableField("create_time")
    private Date createTime;
    
    /** 更新时间 */
    @TableField("update_time")
    private Date updateTime;
}