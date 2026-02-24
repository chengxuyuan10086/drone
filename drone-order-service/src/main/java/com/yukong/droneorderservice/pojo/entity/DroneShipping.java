package com.yukong.droneorderservice.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 物流信息表实体类
 */
@Data
@TableName("drone_shipping")
public class DroneShipping implements Serializable {

    
    /** 物流ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** 订单ID */
    @TableField("order_id")
    private Long orderId;
    
    /** 物流公司 */
    @TableField("shipping_company")
    private String shippingCompany;
    
    /** 物流单号 */
    @TableField("shipping_no")
    private String shippingNo;
    
    /** 物流状态(0:待发货 1:已发货 2:运输中 3:已签收) */
    @TableField("shipping_status")
    private Integer shippingStatus;
    
    /** 发货时间 */
    @TableField("shipping_time")
    private Date shippingTime;
    
    /** 签收时间 */
    @TableField("receive_time")
    private Date receiveTime;
    
    /** 物流跟踪信息(JSON格式) */
    @TableField("tracking_info")
    private String trackingInfo;
    
    /** 创建时间 */
    @TableField("create_time")
    private Date createTime;
    
    /** 更新时间 */
    @TableField("update_time")
    private Date updateTime;
}