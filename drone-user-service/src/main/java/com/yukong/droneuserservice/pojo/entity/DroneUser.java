package com.yukong.droneuserservice.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户实体类
 */
@Data
@TableName("user")
public class DroneUser implements Serializable {

    @TableId(type = IdType.AUTO)
    /** 用户id */
    private Long id;
    
    /** 用户名 */
    private String name;
    
    /** 密码 */
    private String password;
    
    /** 性别(0:男,1:女) */
    private Integer gender;
    
    /** 生日 */
    private Date birthday;
    
    /** 手机号 */
    private String phone;
    
    /** 邮箱 */
    private String email;
    
    /** 头像URL */
    private String avatar;
    
    /** 创建时间 */
    private Date createTime;
    
    /** 更新时间 */
    private Date updateTime;

    /** 用户角色(0:管理员,1:商家,2:普通用户) */
    private Integer role = 2; // 默认为普通用户
}