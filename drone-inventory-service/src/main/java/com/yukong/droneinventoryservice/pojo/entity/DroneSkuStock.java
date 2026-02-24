package com.yukong.droneinventoryservice.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * SKU库存表实体类
 */
@Data
@TableName("drone_sku_stock")
public class DroneSkuStock implements Serializable {

    
    /** 库存ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** SKU ID */
    @TableField("sku_id")
    private Long skuId;
    
    /** 当前库存数量 */
    @TableField("current_stock")
    private Integer currentStock;
    
    /** 库存预警阈值 */
    @TableField("stock_threshold")
    private Integer stockThreshold;
    
    /** 创建时间 */
    @TableField("create_time")
    private Date createTime;
    
    /** 更新时间 */
    @TableField("update_time")
    private Date updateTime;
}