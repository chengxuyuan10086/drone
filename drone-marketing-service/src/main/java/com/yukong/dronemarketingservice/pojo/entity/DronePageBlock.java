package com.yukong.dronemarketingservice.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 页面区块配置表实体类
 */
@Data
@TableName("drone_page_block")
public class DronePageBlock implements Serializable {

    
    /** 区块ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** 页面名称（如：home） */
    @TableField("page_name")
    private String pageName;
    
    /** 区块标识（如：recommend） */
    @TableField("block_key")
    private String blockKey;
    
    /** 区块标题 */
    @TableField("title")
    private String title;
    
    /** 内容类型(1:商品列表 2:分类 3:自定义) */
    @TableField("content_type")
    private Integer contentType;
    
    /** 内容配置（JSON格式） */
    @TableField("content_value")
    private String contentValue;
    
    /** 是否显示 */
    @TableField("is_visible")
    private Integer isVisible;
    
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