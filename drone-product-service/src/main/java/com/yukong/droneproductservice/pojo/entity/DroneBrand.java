package com.yukong.droneproductservice.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 品牌表实体类
 */
@Data
@TableName("drone_brand")
public class DroneBrand implements Serializable {

    
    /** 品牌ID */
    @TableId("id")
    private Long id;
    
    /** 品牌名称 */
    @TableField("name")
    private String name;
    
    /** 品牌英文名 */
    @TableField("english_name")
    private String englishName;
    
    /** 品牌Logo URL */
    @TableField("logo")
    private String logo;
    
    /** 品牌描述 */
    @TableField("description")
    private String description;
    
    /** 品牌官网 */
    @TableField("website")
    private String website;
    
    /** 排序序号 */
    @TableField("sort")
    private Integer sort;
    
    /** 是否启用(1:启用 0:禁用) */
    @TableField("is_enabled")
    private Integer isEnabled;
    
    /** 创建时间 */
    @TableField("create_time")
    private Date createTime;
    
    /** 更新时间 */
    @TableField("update_time")
    private Date updateTime;
}