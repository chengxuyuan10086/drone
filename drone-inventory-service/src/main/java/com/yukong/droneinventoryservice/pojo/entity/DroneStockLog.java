package com.yukong.droneinventoryservice.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 库存操作日志表实体类
 */
@Data
@TableName("drone_stock_log")
public class DroneStockLog implements Serializable {

    
    /** 日志ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** SKU ID */
    @TableField("sku_id")
    private Long skuId;
    
    /** 库存变动数量(正:增加 负:减少) */
    @TableField("change_amount")
    private Integer changeAmount;
    
    /** 变动后库存 */
    @TableField("current_stock")
    private Integer currentStock;
    
    /** 操作类型(1:订单扣减 2:手动调整 3:退货入库) */
    @TableField("operation_type")
    private Integer operationType;
    
    /** 关联订单ID */
    @TableField("order_id")
    private Long orderId;
    
    /** 操作人 */
    @TableField("operator")
    private String operator;
    
    /** 备注 */
    @TableField("remark")
    private String remark;
    
    /** 创建时间 */
    @TableField("create_time")
    private Date createTime;
}