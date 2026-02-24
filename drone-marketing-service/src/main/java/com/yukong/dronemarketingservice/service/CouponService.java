package com.yukong.dronemarketingservice.service;

import com.yukong.dronemarketingservice.pojo.entity.DroneCoupon;
import java.util.List;

public interface CouponService {
    List<DroneCoupon> getAvailableCoupons();
    boolean claimCoupon(Long couponId, Long userId);
    List<DroneCoupon> getUserAvailableCoupons(Long userId, Double amount);
}