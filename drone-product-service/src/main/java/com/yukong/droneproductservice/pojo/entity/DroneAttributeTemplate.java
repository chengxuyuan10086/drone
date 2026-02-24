package com.yukong.droneproductservice.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 属性模版实体类
 */
@Data
@TableName("drone_attribute_template")
public class DroneAttributeTemplate implements Serializable {

    
    /** 数据id */
    @TableId("id")
    private Long id;
    
    /** 属性模版名称 */
    @TableField("name")
    private String name;
    
    /** 属性模版名称的拼音 */
    @TableField("pinyin")
    private String pinyin;
    
    /** 关键词列表，各关键词使用英文的逗号分隔 */
    @TableField("keywords")
    private String keywords;
    
    /** 排序序号 */
    @TableField("sort")
    private Integer sort;
    
    /** 数据创建时间 */
    @TableField("create_time")
    private Date createTime;
    
    /** 数据更新时间 */
    @TableField("update_time")
    private Date updateTime;
}