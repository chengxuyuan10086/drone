package com.yukong.dronecartservice.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 购物车表实体类
 */
@Data
@TableName("drone_cart")
public class DroneCart implements Serializable {

    
    /** 购物车项ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** 用户ID */
    @TableField("user_id")
    private Long userId;

    
    /** 商品数量 */
    @TableField("quantity")
    private Integer quantity;
    
    /** 是否选中(1:是 0:否) */
    @TableField("selected")
    private Integer selected;
    
    /** 创建时间 */
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    
    /** 更新时间 */
    @TableField("update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    @TableField("product_id")
    private Long productId;
}
