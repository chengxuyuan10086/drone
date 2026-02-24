package com.yukong.droneuserservice.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户地址实体类
 */
@Data
@TableName("user_address")
public class UserAddress implements Serializable {
    
    /** 地址ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** 用户ID */
    @TableField("user_id")
    private Long userId;
    
    /** 收货人姓名 */
    @TableField("consignee")
    private String consignee;
    
    /** 联系电话 */
    @TableField("phone")
    private String phone;
    
    /** 省份 */
    @TableField("province")
    private String province;
    
    /** 城市 */
    @TableField("city")
    private String city;
    
    /** 区县 */
    @TableField("district")
    private String district;
    
    /** 详细地址 */
    @TableField("address")
    private String address;
    
    /** 邮政编码 */
    @TableField("zip_code")
    private String zipCode;
    
    /** 是否默认地址(0:否,1:是) */
    @TableField("is_default")
    private Integer isDefault;
    
    /** 创建时间 */
    @TableField("create_time")
    private Date createTime;
    
    /** 更新时间 */
    @TableField("update_time")
    private Date updateTime;
}