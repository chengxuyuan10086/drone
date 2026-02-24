package com.yukong.dronemarketingservice.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yukong.dronemarketingservice.pojo.entity.*;

import java.math.BigDecimal;
import java.util.List;

public interface MarketingService extends IService<DroneAdvertisement> {
    
    // 广告相关接口
    /**
     * 添加广告
     */
    boolean addAdvertisement(DroneAdvertisement advertisement);
    
    /**
     * 更新广告
     */
    boolean updateAdvertisement(DroneAdvertisement advertisement);
    
    /**
     * 删除广告
     */
    boolean deleteAdvertisement(Long id);
    
    /**
     * 获取启用的广告列表
     */
    List<DroneAdvertisement> getActiveAdvertisements(String position);
    
    // 轮播图相关接口
    /**
     * 添加轮播图
     */
    boolean addBanner(DroneBanner banner);
    
    /**
     * 更新轮播图
     */
    boolean updateBanner(DroneBanner banner);
    
    /**
     * 删除轮播图
     */
    boolean deleteBanner(Long id);
    
    /**
     * 获取启用的轮播图列表
     */
    List<DroneBanner> getActiveBanners();
    
    // 优惠券相关接口
    /**
     * 添加优惠券
     */
    boolean addCoupon(DroneCoupon coupon);
    
    /**
     * 更新优惠券
     */
    boolean updateCoupon(DroneCoupon coupon);
    
    /**
     * 删除优惠券
     */
    boolean deleteCoupon(Long id);
    
    /**
     * 获取有效的优惠券列表
     */
    List<DroneCoupon> getAvailableCoupons();
    
    /**
     * 用户领取优惠券
     */
    boolean claimCoupon(Long userId, Long couponId);
    
    /**
     * 获取用户可用的优惠券列表
     */
    List<DroneCoupon> getUserAvailableCoupons(Long userId, BigDecimal amount);
    
    /**
     * 使用优惠券
     */
    boolean useCoupon(Long userId, Long couponId, Long orderId);
    
    /**
     * 退还优惠券（订单取消时）
     */
    boolean refundCoupon(Long userId, Long couponId, Long orderId);
    
    // 视频相关接口
    /**
     * 添加视频
     */
    boolean addVideo(DroneVideo video);
    
    /**
     * 更新视频
     */
    boolean updateVideo(DroneVideo video);
    
    /**
     * 删除视频
     */
    boolean deleteVideo(Long id);
    
    /**
     * 获取推荐视频列表
     */
    IPage<DroneVideo> getRecommendedVideos(Integer page, Integer size);

    /**
     * 获取推荐视频列表（按数量）
     */
    List<DroneVideo> getRecommendedVideosByCount(Integer size);
    
    /**
     * 更新视频观看次数
     */
    boolean updateVideoViewCount(Long videoId);
    
    // 页面区块相关接口
    /**
     * 添加页面区块
     */
    boolean addPageBlock(DronePageBlock pageBlock);
    
    /**
     * 更新页面区块
     */
    boolean updatePageBlock(DronePageBlock pageBlock);
    
    /**
     * 删除页面区块
     */
    boolean deletePageBlock(Long id);
    
    /**
     * 根据页面名称和区块标识获取页面区块
     */
    DronePageBlock getPageBlock(String pageName, String blockKey);
}