package com.yukong.droneproductservice.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * SKU（Stock Keeping Unit）实体类
 */
@Data
@TableName("drone_sku")
public class DroneSku implements Serializable {

    
    /** 数据id */
    @TableId("id")
    private Long id;
    
    /** SPU id */
    @TableField("spu_id")
    private Long spuId;
    
    /** 标题 */
    @TableField("title")
    private String title;
    
    /** 条型码 */
    @TableField("bar_code")
    private String barCode;
    
    /** 属性模版id */
    @TableField("attribute_template_id")
    private Long attributeTemplateId;
    
    /** 全部属性，使用JSON格式表示 */
    @TableField("specifications")
    private String specifications;
    
    /** 相册id */
    @TableField("album_id")
    private Long albumId;
    
    /** 组图URLs，使用JSON格式表示 */
    @TableField("pictures")
    private String pictures;
    
    /** 商品详情视频URL */
    @TableField("video_url")
    private String videoUrl;
    
    /** 单价 */
    @TableField("price")
    private BigDecimal price;
    
    /** 当前库存 */
    @TableField("stock")
    private Integer stock;
    
    /** 库存预警阈值 */
    @TableField("stock_threshold")
    private Integer stockThreshold;
    
    /** 销量（冗余） */
    @TableField("sales")
    private Integer sales;
    
    /** 买家评论数量总和（冗余） */
    @TableField("comment_count")
    private Integer commentCount;
    
    /** 买家好评数量总和（冗余） */
    @TableField("positive_comment_count")
    private Integer positiveCommentCount;
    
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