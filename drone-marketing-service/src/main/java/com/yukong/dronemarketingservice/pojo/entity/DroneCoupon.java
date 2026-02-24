package com.yukong.dronemarketingservice.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


/**
 * 优惠券表实体类
 */
@Data
@TableName("drone_coupon")
public class DroneCoupon implements Serializable {

    
    /** 优惠券ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** 优惠券名称 */
    @TableField("name")
    private String name;
    
    /** 类型(1:满减 2:折扣 3:无门槛) */
    @TableField("type")
    private Integer type;
    
    /** 优惠金额/折扣率 */
    @TableField("amount")
    private BigDecimal amount;
    
    /** 最低消费金额(仅满减券需要) */
    @TableField("min_amount")
    private BigDecimal minAmount;
    
    /** 有效期开始时间 */
    @TableField("start_time")
    private Date startTime;
    
    /** 有效期结束时间 */
    @TableField("end_time")
    private Date endTime;
    
    /** 发放总量 */
    @TableField("total_count")
    private Integer totalCount;
    
    /** 剩余数量 */
    @TableField("remaining_count")
    private Integer remainingCount;
    
    /** 状态(1:未开始 2:进行中 3:已结束) */
    @TableField("status")
    private Integer status;
    
    /** 创建时间 */
    @TableField("create_time")
    private Date createTime;
    
    /** 更新时间 */
    @TableField("update_time")
    private Date updateTime;
}