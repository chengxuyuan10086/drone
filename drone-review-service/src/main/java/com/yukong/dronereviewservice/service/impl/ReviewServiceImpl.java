package com.yukong.dronereviewservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yukong.dronereviewservice.mapper.DroneCommentMapper;
import com.yukong.dronereviewservice.pojo.entity.DroneComment;
import com.yukong.dronereviewservice.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class ReviewServiceImpl extends ServiceImpl<DroneCommentMapper, DroneComment> implements ReviewService {
    
    @Autowired
    private DroneCommentMapper droneCommentMapper;
    
    @Override
    public boolean addComment(DroneComment comment) {
        comment.setCreateTime(new Date());
        comment.setUpdateTime(new Date());
        // 默认状态为已审核
        if (comment.getStatus() == null) {
            comment.setStatus(1);
        }
        return droneCommentMapper.insert(comment) > 0;
    }
    
    @Override
    public IPage<DroneComment> getCommentsByProductId(Long productId, Integer page, Integer size) {
        Page<DroneComment> pageObj = new Page<>(page != null ? page : 1, size != null ? size : 10);
        QueryWrapper<DroneComment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("product_id", productId);
        queryWrapper.orderByDesc("create_time");
        return droneCommentMapper.selectPage(pageObj, queryWrapper);
    }
    
    @Override
    public DroneComment getCommentByOrderId(Long orderId) {
        QueryWrapper<DroneComment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", orderId);
        return droneCommentMapper.selectOne(queryWrapper);
    }
    
    @Override
    public boolean updateCommentStatus(Long commentId, Integer status) {
        DroneComment comment = new DroneComment();
        comment.setId(commentId);
        comment.setStatus(status);
        comment.setUpdateTime(new Date());
        return droneCommentMapper.updateById(comment) > 0;
    }
    
    @Override
    public boolean replyToComment(Long commentId, String replyContent) {
        DroneComment comment = new DroneComment();
        comment.setId(commentId);
        comment.setReplyContent(replyContent);
        comment.setReplyTime(new Date());
        comment.setUpdateTime(new Date());
        return droneCommentMapper.updateById(comment) > 0;
    }
    
    @Override
    public IPage<DroneComment> getCommentsByUserId(Long userId, Integer page, Integer size) {
        Page<DroneComment> pageObj = new Page<>(page != null ? page : 1, size != null ? size : 10);
        QueryWrapper<DroneComment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByDesc("create_time");
        return droneCommentMapper.selectPage(pageObj, queryWrapper);
    }
    
    @Override
    public Double getAverageRatingByProductId(Long productId) {
        // 修复方法调用参数不匹配问题，直接传递productId而不是QueryWrapper
        return droneCommentMapper.selectAvgRating(productId);
    }
}