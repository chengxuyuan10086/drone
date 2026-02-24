package com.yukong.dronereviewservice.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 评价表实体类
 */
@Data
@TableName("drone_comment")
public class DroneComment implements Serializable {

    
    /** 评价ID */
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
    
    /** 产品ID */
    @TableField("product_id")
    private Long productId;
    
    /** 产品类型(1:无人机 2:配件) */
    @TableField("product_type")
    private Integer productType;
    
    /** 产品名称 */
    @TableField("product_name")
    private String productName;
    
    /** 评分(1-5) */
    @TableField("rating")
    private Integer rating;
    
    /** 评价内容 */
    @TableField("content")
    private String content;
    
    /** 评价图片(多张图片URL,逗号分隔) */
    @TableField("pictures")
    private String pictures;
    
    /** 是否匿名(0:否 1:是) */
    @TableField("is_anonymous")
    private Integer isAnonymous;
    
    /** 状态(0:待审核 1:已发布 2:已屏蔽) */
    @TableField("status")
    private Integer status;
    
    /** 商家回复内容 */
    @TableField("reply_content")
    private String replyContent;
    
    /** 商家回复时间 */
    @TableField("reply_time")
    private Date replyTime;
    
    /** 创建时间 */
    @TableField("create_time")
    private Date createTime;
    
    /** 更新时间 */
    @TableField("update_time")
    private Date updateTime;
}