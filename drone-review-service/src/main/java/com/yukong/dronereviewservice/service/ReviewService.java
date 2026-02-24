package com.yukong.dronereviewservice.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yukong.dronereviewservice.pojo.entity.DroneComment;

public interface ReviewService extends IService<DroneComment> {
    
    /**
     * 添加商品评价
     * @param comment 评价信息
     * @return 是否添加成功
     */
    boolean addComment(DroneComment comment);
    
    /**
     * 根据商品ID获取评价列表
     * @param productId 商品ID
     * @param page 页码
     * @param size 每页大小
     * @return 评价分页列表
     */
    IPage<DroneComment> getCommentsByProductId(Long productId, Integer page, Integer size);
    
    /**
     * 根据订单ID获取评价
     * @param orderId 订单ID
     * @return 评价信息
     */
    DroneComment getCommentByOrderId(Long orderId);
    
    /**
     * 更新评价状态
     * @param commentId 评价ID
     * @param status 状态
     * @return 是否更新成功
     */
    boolean updateCommentStatus(Long commentId, Integer status);
    
    /**
     * 商家回复评价
     * @param commentId 评价ID
     * @param replyContent 回复内容
     * @return 是否回复成功
     */
    boolean replyToComment(Long commentId, String replyContent);
    
    /**
     * 根据用户ID获取评价列表
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页大小
     * @return 评价分页列表
     */
    IPage<DroneComment> getCommentsByUserId(Long userId, Integer page, Integer size);
    
    /**
     * 获取商品平均评分
     * @param productId 商品ID
     * @return 平均评分
     */
    Double getAverageRatingByProductId(Long productId);
    
    /**
     * 获取商品各星级评价数量
     * @param productId 商品ID
     * @return 各星级评价数量
     */
    // Map<Integer, Integer> getRatingDistributionByProductId(Long productId);
}