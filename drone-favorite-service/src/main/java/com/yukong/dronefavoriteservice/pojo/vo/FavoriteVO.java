package com.yukong.dronefavoriteservice.pojo.vo;

import com.yukong.dronefavoriteservice.pojo.entity.DroneFavorite;
import lombok.Data;

import java.util.Date;

/**
 * 收藏视图对象，包含收藏信息和商品信息
 */
@Data
public class FavoriteVO {
    private Long id;
    private Long userId;
    private Long spuId;
    private Date createTime;
    private Date updateTime;
    private Object product; // 商品信息

    public static FavoriteVO fromEntity(DroneFavorite favorite, Object product) {
        FavoriteVO vo = new FavoriteVO();
        vo.setId(favorite.getId());
        vo.setUserId(favorite.getUserId());
        vo.setSpuId(favorite.getSpuId());
        vo.setCreateTime(favorite.getCreateTime());
        vo.setUpdateTime(favorite.getUpdateTime());
        vo.setProduct(product);
        return vo;
    }
}