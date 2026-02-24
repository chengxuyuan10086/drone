package com.yukong.dronefavoriteservice.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户收藏表实体类
 */
@Data
@TableName("drone_favorite")
public class DroneFavorite implements Serializable {

    
    /** 收藏ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** 用户ID */
    @TableField("user_id")
    private Long userId;
    
    /** SPU ID */
    @TableField("spu_id")
    private Long spuId;
    
    /** 创建时间 */
    @TableField("create_time")
    private Date createTime;
    
    /** 更新时间 */
    @TableField("update_time")
    private Date updateTime;
}