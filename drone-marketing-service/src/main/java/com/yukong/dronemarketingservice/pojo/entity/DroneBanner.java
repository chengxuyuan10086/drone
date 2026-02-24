package com.yukong.dronemarketingservice.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 首页轮播图表实体类
 */
@Data
@TableName("drone_banner")
public class DroneBanner implements Serializable {

    
    /** 轮播图ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** 标题 */
    @TableField("title")
    private String title;
    
    /** 图片URL */
    @TableField("image_url")
    private String imageUrl;
    
    /** 视频URL（可选） */
    @TableField("video_url")
    private String videoUrl;
    
    /** 链接类型(1:商品 2:分类 3:自定义URL) */
    @TableField("link_type")
    private Integer linkType;
    
    /** 链接值（商品ID/分类ID/URL） */
    @TableField("link_value")
    private String linkValue;
    
    /** 排序序号 */
    @TableField("sort")
    private Integer sort;
    
    /** 是否启用(1:是 0:否) */
    @TableField("is_active")
    private Integer isActive;
    
    /** 展示开始时间 */
    @TableField("start_time")
    private Date startTime;
    
    /** 展示结束时间 */
    @TableField("end_time")
    private Date endTime;
    
    /** 创建时间 */
    @TableField("create_time")
    private Date createTime;
    
    /** 更新时间 */
    @TableField("update_time")
    private Date updateTime;
}