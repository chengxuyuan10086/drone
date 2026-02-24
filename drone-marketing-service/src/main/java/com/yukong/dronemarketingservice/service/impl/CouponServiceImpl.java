package com.yukong.dronemarketingservice.service.impl;


import com.yukong.dronemarketingservice.pojo.entity.DroneCoupon;
import com.yukong.dronemarketingservice.service.CouponService;
import com.yukong.dronemarketingservice.service.MarketingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CouponServiceImpl implements CouponService {
    
    @Autowired
    private MarketingService marketingService;

    @Override
    public List<DroneCoupon> getAvailableCoupons() {
        // 使用MarketingService中的实现来获取可用优惠券
        return marketingService.getAvailableCoupons();
    }

    @Override
    public boolean claimCoupon(Long couponId, Long userId) {
        // 使用MarketingService中的实现来领取优惠券
        return marketingService.claimCoupon(userId, couponId);
    }

    @Override
    public List<DroneCoupon> getUserAvailableCoupons(Long userId, Double amount) {
        // 使用MarketingService中的实现来获取用户可用优惠券
        BigDecimal amountDecimal = amount != null ? BigDecimal.valueOf(amount) : BigDecimal.ZERO;
        return marketingService.getUserAvailableCoupons(userId, amountDecimal);
    }
}