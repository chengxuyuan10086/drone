package com.yukong.dronemarketingservice.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户优惠券关联表实体类
 */
@Data
@TableName("drone_user_coupon")
public class DroneUserCoupon implements Serializable {

    
    /** 关联ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** 用户ID */
    @TableField("user_id")
    private Long userId;
    
    /** 优惠券ID */
    @TableField("coupon_id")
    private Long couponId;
    
    /** 状态(0:未使用 1:已使用 2:已过期) */
    @TableField("status")
    private Integer status;
    
    /** 使用的订单ID */
    @TableField("order_id")
    private Long orderId;
    
    /** 使用时间 */
    @TableField("use_time")
    private Date useTime;
    
    /** 领取时间 */
    @TableField("create_time")
    private Date createTime;
    
    /** 更新时间 */
    @TableField("update_time")
    private Date updateTime;
}