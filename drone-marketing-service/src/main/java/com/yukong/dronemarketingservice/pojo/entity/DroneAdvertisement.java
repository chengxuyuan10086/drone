package com.yukong.dronemarketingservice.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 广告位表实体类
 */
@Data
@TableName("drone_advertisement")
public class DroneAdvertisement implements Serializable {

    
    /** 广告ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** 广告位名称 */
    @TableField("name")
    private String name;
    
    /** 页面位置标识（如：home_top） */
    @TableField("position")
    private String position;
    
    /** 内容类型(1:图片 2:视频 3:HTML) */
    @TableField("content_type")
    private Integer contentType;
    
    /** 内容URL */
    @TableField("content_url")
    private String contentUrl;
    
    /** HTML内容 */
    @TableField("html_content")
    private String htmlContent;
    
    /** 跳转目标 */
    @TableField("link_target")
    private String linkTarget;
    
    /** 是否启用 */
    @TableField("is_active")
    private Integer isActive;
    
    /** 开始展示时间 */
    @TableField("start_time")
    private Date startTime;
    
    /** 结束展示时间 */
    @TableField("end_time")
    private Date endTime;
    
    /** 排序 */
    @TableField("sort")
    private Integer sort;
    
    /** 创建时间 */
    @TableField("create_time")
    private Date createTime;
    
    /** 更新时间 */
    @TableField("update_time")
    private Date updateTime;
}