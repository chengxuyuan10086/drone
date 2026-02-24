package com.yukong.dronefavoriteservice.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yukong.dronefavoriteservice.pojo.entity.DroneFavorite;
import com.yukong.dronefavoriteservice.pojo.vo.FavoriteVO;

public interface FavoriteService extends IService<DroneFavorite> {
    
    /**
     * 添加收藏
     * @param userId 用户ID
     * @param spuId SPU ID
     * @return 是否添加成功
     */
    boolean addFavorite(Long userId, Long spuId);
    
    /**
     * 删除收藏
     * @param userId 用户ID
     * @param spuId SPU ID
     * @return 是否删除成功
     */
    boolean removeFavorite(Long userId, Long spuId);
    
    /**
     * 判断是否已收藏
     * @param userId 用户ID
     * @param spuId SPU ID
     * @return 是否已收藏
     */
    boolean isFavorite(Long userId, Long spuId);
    
    /**
     * 获取用户收藏列表
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页数量
     * @return 收藏分页列表
     */
    IPage<FavoriteVO> getFavoritesByUser(Long userId, Integer page, Integer size);
    
    /**
     * 批量删除收藏
     * @param userId 用户ID
     * @param spuIds SPU ID列表
     * @return 是否删除成功
     */
    boolean batchRemoveFavorites(Long userId, Long[] spuIds);
}