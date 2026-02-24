package com.yukong.dronemarketingservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yukong.dronemarketingservice.mapper.*;
import com.yukong.dronemarketingservice.pojo.entity.*;
import com.yukong.dronemarketingservice.service.MarketingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MarketingServiceImpl extends ServiceImpl<DroneAdvertisementMapper, DroneAdvertisement> implements MarketingService {
    
    @Autowired
    private DroneAdvertisementMapper droneAdvertisementMapper;
    
    @Autowired
    private DroneBannerMapper droneBannerMapper;
    
    @Autowired
    private DroneCouponMapper droneCouponMapper;
    
    @Autowired
    private DroneUserCouponMapper droneUserCouponMapper;
    
    @Autowired
    private DroneVideoMapper droneVideoMapper;
    
    @Autowired
    private DronePageBlockMapper dronePageBlockMapper;
    
    // 广告相关实现
    @Override
    public boolean addAdvertisement(DroneAdvertisement advertisement) {
        advertisement.setCreateTime(new Date());
        advertisement.setUpdateTime(new Date());
        return droneAdvertisementMapper.insert(advertisement) > 0;
    }
    
    @Override
    public boolean updateAdvertisement(DroneAdvertisement advertisement) {
        advertisement.setUpdateTime(new Date());
        return droneAdvertisementMapper.updateById(advertisement) > 0;
    }
    
    @Override
    public boolean deleteAdvertisement(Long id) {
        return droneAdvertisementMapper.deleteById(id) > 0;
    }
    
    @Override
    public List<DroneAdvertisement> getActiveAdvertisements(String position) {
        QueryWrapper<DroneAdvertisement> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("position", position);
        queryWrapper.eq("is_active", 1); // 1表示启用
        queryWrapper.le("start_time", new Date());
        queryWrapper.ge("end_time", new Date());
        queryWrapper.orderByAsc("sort");
        return droneAdvertisementMapper.selectList(queryWrapper);
    }
    
    // 轮播图相关实现
    @Override
    public boolean addBanner(DroneBanner banner) {
        banner.setCreateTime(new Date());
        banner.setUpdateTime(new Date());
        return droneBannerMapper.insert(banner) > 0;
    }
    
    @Override
    public boolean updateBanner(DroneBanner banner) {
        banner.setUpdateTime(new Date());
        return droneBannerMapper.updateById(banner) > 0;
    }
    
    @Override
    public boolean deleteBanner(Long id) {
        return droneBannerMapper.deleteById(id) > 0;
    }
    
    @Override
    public List<DroneBanner> getActiveBanners() {
        QueryWrapper<DroneBanner> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_active", 1); // 1表示启用
        queryWrapper.le("start_time", new Date());
        queryWrapper.ge("end_time", new Date());
        queryWrapper.orderByAsc("sort");
        return droneBannerMapper.selectList(queryWrapper);
    }
    
    // 优惠券相关实现
    @Override
    public boolean addCoupon(DroneCoupon coupon) {
        coupon.setCreateTime(new Date());
        coupon.setUpdateTime(new Date());
        return droneCouponMapper.insert(coupon) > 0;
    }
    
    @Override
    public boolean updateCoupon(DroneCoupon coupon) {
        coupon.setUpdateTime(new Date());
        return droneCouponMapper.updateById(coupon) > 0;
    }
    
    @Override
    public boolean deleteCoupon(Long id) {
        return droneCouponMapper.deleteById(id) > 0;
    }
    
    @Override
    public List<DroneCoupon> getAvailableCoupons() {
        QueryWrapper<DroneCoupon> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1); // 1表示有效
        queryWrapper.le("start_time", new Date());
        queryWrapper.ge("end_time", new Date());
        queryWrapper.gt("remaining_count", 0); // 库存大于0
        return droneCouponMapper.selectList(queryWrapper);
    }
    
    @Override
    public boolean claimCoupon(Long userId, Long couponId) {
        // 检查优惠券是否存在且有效
        DroneCoupon coupon = droneCouponMapper.selectById(couponId);
        if (coupon == null || coupon.getStatus() != 1 || coupon.getRemainingCount() <= 0) {
            return false;
        }
        
        // 检查用户是否已领取过该优惠券
        QueryWrapper<DroneUserCoupon> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("coupon_id", couponId);
        if (droneUserCouponMapper.selectCount(queryWrapper) > 0) {
            return false; // 用户已领取
        }
        
        // 插入用户优惠券记录
        DroneUserCoupon userCoupon = new DroneUserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setStatus(0); // 0表示未使用
        userCoupon.setCreateTime(new Date());
        userCoupon.setUpdateTime(new Date());
        boolean result = droneUserCouponMapper.insert(userCoupon) > 0;
        
        // 更新优惠券库存
        if (result) {
            coupon.setRemainingCount(coupon.getRemainingCount() - 1);
            coupon.setUpdateTime(new Date());
            droneCouponMapper.updateById(coupon);
        }
        
        return result;
    }
    
    @Override
    public List<DroneCoupon> getUserAvailableCoupons(Long userId, BigDecimal amount) {
        // 获取用户拥有的未使用的优惠券
        QueryWrapper<DroneUserCoupon> userCouponQuery = new QueryWrapper<>();
        userCouponQuery.eq("user_id", userId);
        userCouponQuery.eq("status", 0); // 0表示未使用
        
        List<DroneUserCoupon> userCoupons = droneUserCouponMapper.selectList(userCouponQuery);
        if (userCoupons.isEmpty()) {
            return List.of();
        }
        
        // 获取对应的优惠券信息
        List<Long> couponIds = userCoupons.stream()
                .map(DroneUserCoupon::getCouponId)
                .collect(Collectors.toList());
        
        QueryWrapper<DroneCoupon> couponQuery = new QueryWrapper<>();
        couponQuery.in("id", couponIds);
        couponQuery.eq("status", 1); // 1表示有效
        couponQuery.le("min_amount", amount); // 满足最低消费金额
        couponQuery.le("start_time", new Date());
        couponQuery.ge("end_time", new Date());
        
        return droneCouponMapper.selectList(couponQuery);
    }
    
    @Override
    public boolean useCoupon(Long userId, Long couponId, Long orderId) {
        // 更新用户优惠券状态
        QueryWrapper<DroneUserCoupon> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("coupon_id", couponId);
        queryWrapper.eq("status", 0); // 0表示未使用
        
        DroneUserCoupon userCoupon = droneUserCouponMapper.selectOne(queryWrapper);
        if (userCoupon == null) {
            return false;
        }
        
        userCoupon.setStatus(1); // 1表示已使用
        userCoupon.setUseTime(new Date());
        userCoupon.setOrderId(orderId);
        userCoupon.setUpdateTime(new Date());
        
        return droneUserCouponMapper.updateById(userCoupon) > 0;
    }
    
    @Override
    public boolean refundCoupon(Long userId, Long couponId, Long orderId) {
        // 退还用户优惠券（订单取消时）
        QueryWrapper<DroneUserCoupon> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("coupon_id", couponId);
        queryWrapper.eq("order_id", orderId);
        queryWrapper.eq("status", 1); // 1表示已使用
        
        DroneUserCoupon userCoupon = droneUserCouponMapper.selectOne(queryWrapper);
        if (userCoupon == null) {
            return false;
        }
        
        userCoupon.setStatus(0); // 重新设为未使用
        userCoupon.setUseTime(null);
        userCoupon.setOrderId(null);
        userCoupon.setUpdateTime(new Date());
        
        boolean result = droneUserCouponMapper.updateById(userCoupon) > 0;
        
        // 更新优惠券库存
        if (result) {
            DroneCoupon coupon = droneCouponMapper.selectById(couponId);
            if (coupon != null) {
                coupon.setRemainingCount(coupon.getRemainingCount() + 1);
                coupon.setUpdateTime(new Date());
                droneCouponMapper.updateById(coupon);
            }
        }
        
        return result;
    }
    
    // 视频相关实现
    @Override
    public boolean addVideo(DroneVideo video) {
        video.setCreateTime(new Date());
        video.setUpdateTime(new Date());
        return droneVideoMapper.insert(video) > 0;
    }
    
    @Override
    public boolean updateVideo(DroneVideo video) {
        video.setUpdateTime(new Date());
        return droneVideoMapper.updateById(video) > 0;
    }
    
    @Override
    public boolean deleteVideo(Long id) {
        return droneVideoMapper.deleteById(id) > 0;
    }
    
    @Override
    public IPage<DroneVideo> getRecommendedVideos(Integer page, Integer size) {
        Page<DroneVideo> pageObj = new Page<>(page, size);
        QueryWrapper<DroneVideo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_recommend", 1); // 1表示推荐
        queryWrapper.orderByDesc("create_time");
        return droneVideoMapper.selectPage(pageObj, queryWrapper);
    }
    
    @Override
    public List<DroneVideo> getRecommendedVideosByCount(Integer size) {
        QueryWrapper<DroneVideo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_recommend", 1); // 1表示推荐
        queryWrapper.orderByDesc("create_time");
        queryWrapper.last("LIMIT " + size);
        return droneVideoMapper.selectList(queryWrapper);
    }
    
    @Override
    public boolean updateVideoViewCount(Long videoId) {
        DroneVideo video = droneVideoMapper.selectById(videoId);
        if (video == null) {
            return false;
        }
        
        // 更新观看次数，将viewCount加1
        video.setViewCount((video.getViewCount() == null ? 0 : video.getViewCount()) + 1);
        video.setUpdateTime(new Date());
        
        return droneVideoMapper.updateById(video) > 0;
    }
    
    // 页面区块相关实现
    @Override
    public boolean addPageBlock(DronePageBlock pageBlock) {
        pageBlock.setCreateTime(new Date());
        pageBlock.setUpdateTime(new Date());
        return dronePageBlockMapper.insert(pageBlock) > 0;
    }
    
    @Override
    public boolean updatePageBlock(DronePageBlock pageBlock) {
        pageBlock.setUpdateTime(new Date());
        return dronePageBlockMapper.updateById(pageBlock) > 0;
    }
    
    @Override
    public boolean deletePageBlock(Long id) {
        return dronePageBlockMapper.deleteById(id) > 0;
    }
    
    @Override
    public DronePageBlock getPageBlock(String pageName, String blockKey) {
        QueryWrapper<DronePageBlock> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("page_name", pageName);
        queryWrapper.eq("block_key", blockKey);
        queryWrapper.eq("is_visible", 1); // 1表示可见
        return dronePageBlockMapper.selectOne(queryWrapper);
    }
}