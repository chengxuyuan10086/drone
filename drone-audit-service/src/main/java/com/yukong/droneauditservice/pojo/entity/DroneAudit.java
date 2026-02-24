package com.yukong.droneauditservice.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 审核记录表实体类
 */
@Data
@TableName("drone_audit")
public class DroneAudit implements Serializable {

    
    /** 审核ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** 业务ID */
    @TableField("business_id")
    private Long businessId;
    
    /** 业务类型(1:SPU 2:评论 3:其他) */
    @TableField("business_type")
    private Integer businessType;
    
    /** 审核状态(0:待审核 1:已通过 2:已拒绝) */
    @TableField("status")
    private Integer status;
    
    /** 审核内容(JSON格式) */
    @TableField("content")
    private String content;
    
    /** 审核备注 */
    @TableField("remark")
    private String remark;
    
    /** 审核人 */
    @TableField("auditor")
    private String auditor;
    
    /** 审核时间 */
    @TableField("audit_time")
    private Date auditTime;
    
    /** 创建时间 */
    @TableField("create_time")
    private Date createTime;
    
    /** 更新时间 */
    @TableField("update_time")
    private Date updateTime;
}