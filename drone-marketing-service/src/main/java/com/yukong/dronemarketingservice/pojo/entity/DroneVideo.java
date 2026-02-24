package com.yukong.dronemarketingservice.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 视频内容表实体类
 */
@Data
@TableName("drone_video")
public class DroneVideo implements Serializable {

    
    /** 视频ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** 视频标题 */
    @TableField("title")
    private String title;
    
    /** 封面图URL */
    @TableField("cover_url")
    private String coverUrl;
    
    /** 视频文件URL */
    @TableField("video_url")
    private String videoUrl;
    
    /** 视频时长（秒） */
    @TableField("duration")
    private Integer duration;
    
    /** 视频描述 */
    @TableField("description")
    private String description;
    
    /** 关联类型(1:商品 2:无链接) */
    @TableField("link_type")
    private Integer linkType;
    
    /** 关联值 */
    @TableField("link_value")
    private String linkValue;
    
    /** 是否推荐(1:是 0:否) */
    @TableField("is_recommend")
    private Integer isRecommend;
    
    /** 排序序号 */
    @TableField("sort")
    private Integer sort;
    
    /** 播放次数 */
    @TableField("view_count")
    private Integer viewCount;
    
    /** 创建时间 */
    @TableField("create_time")
    private Date createTime;
    
    /** 更新时间 */
    @TableField("update_time")
    private Date updateTime;
}