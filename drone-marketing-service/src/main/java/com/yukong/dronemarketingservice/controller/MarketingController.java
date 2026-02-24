package com.yukong.dronemarketingservice.controller;

import com.yukong.dronecommon.dto.ApiResponse;
import com.yukong.dronemarketingservice.pojo.entity.DroneBanner;
import com.yukong.dronemarketingservice.pojo.entity.DroneCoupon;
import com.yukong.dronemarketingservice.pojo.entity.DroneVideo;
import com.yukong.dronemarketingservice.service.BannerService;
import com.yukong.dronemarketingservice.service.CouponService;
import com.yukong.dronemarketingservice.service.VideoService;
import jakarta.annotation.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/marketing")
public class MarketingController {
    
    @Resource
    private BannerService bannerService;
    
    @Resource
    private VideoService videoService;
    
    @Resource
    private CouponService couponService;

    // Banner相关接口
    @GetMapping("/banners/active")
    public ResponseEntity<ApiResponse<List<DroneBanner>>> getActiveBanners() {
        List<DroneBanner> banners = bannerService.getActiveBanners();
        return ResponseEntity.ok(ApiResponse.success(banners));
    }

    @PostMapping("/banners")
    public ResponseEntity<ApiResponse<DroneBanner>> createBanner(@RequestBody DroneBanner banner) {
        DroneBanner savedBanner = bannerService.save(banner);
        return ResponseEntity.ok(ApiResponse.success(savedBanner));
    }

    // Video相关接口
    @GetMapping("/videos/recommended")
    public ResponseEntity<ApiResponse<List<DroneVideo>>> getRecommendedVideos(
            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "6") Integer size) {
        List<DroneVideo> videos = videoService.getRecommendedVideos(page, size);
        return ResponseEntity.ok(ApiResponse.success(videos));
    }

    @PostMapping("/videos")
    public ResponseEntity<ApiResponse<DroneVideo>> createVideo(@RequestBody DroneVideo video) {
        DroneVideo savedVideo = videoService.save(video);
        return ResponseEntity.ok(ApiResponse.success(savedVideo));
    }
    
    @PostMapping("/videos/{videoId}/view")
    public ResponseEntity<ApiResponse<String>> updateVideoViewCount(@PathVariable Long videoId) {
        boolean result = videoService.updateViewCount(videoId);
        if (result) {
            return ResponseEntity.ok(ApiResponse.success("观看次数更新成功"));
        }
        return ResponseEntity.ok(ApiResponse.error("视频不存在或更新失败"));
    }

    // Coupon相关接口
    @GetMapping("/coupons/available")
    public ResponseEntity<ApiResponse<List<DroneCoupon>>> getAvailableCoupons() {
        List<DroneCoupon> coupons = couponService.getAvailableCoupons();
        return ResponseEntity.ok(ApiResponse.success(coupons));
    }

    @PostMapping("/coupons/{couponId}/claim")
    public ResponseEntity<ApiResponse<String>> claimCoupon(@PathVariable Long couponId, @RequestParam Long userId) {
        boolean result = couponService.claimCoupon(couponId, userId);
        if (result) {
            return ResponseEntity.ok(ApiResponse.success("优惠券领取成功"));
        }
        return ResponseEntity.ok(ApiResponse.error("优惠券领取失败"));
    }

    @GetMapping("/coupons/user/{userId}")
    public ResponseEntity<ApiResponse<List<DroneCoupon>>> getUserAvailableCoupons(@PathVariable Long userId, @RequestParam(value = "amount", required = false, defaultValue = "0") Double amount) {
        List<DroneCoupon> coupons = couponService.getUserAvailableCoupons(userId, amount);
        return ResponseEntity.ok(ApiResponse.success(coupons));
    }
}