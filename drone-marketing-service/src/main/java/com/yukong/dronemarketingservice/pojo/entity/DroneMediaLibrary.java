package com.yukong.dronemarketingservice.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 素材库表实体类
 */
@Data
@TableName("drone_media_library")
public class DroneMediaLibrary implements Serializable {

    
    /** 素材ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** 文件名称 */
    @TableField("file_name")
    private String fileName;
    
    /** 文件URL */
    @TableField("file_url")
    private String fileUrl;
    
    /** 文件类型(1:图片 2:视频 3:文档) */
    @TableField("file_type")
    private Integer fileType;
    
    /** 文件大小（KB） */
    @TableField("file_size")
    private Integer fileSize;
    
    /** 分类（如：banner/product） */
    @TableField("category")
    private String category;
    
    /** 上传人ID */
    @TableField("uploader_id")
    private Long uploaderId;
    
    /** 上传时间 */
    @TableField("create_time")
    private Date createTime;
}