package com.yukong.dronereviewservice.controller;

import com.yukong.dronecommon.dto.ApiResponse;
import com.yukong.dronereviewservice.pojo.entity.DroneComment;
import com.yukong.dronereviewservice.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;

@RestController
@RequestMapping("/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @PostMapping
    public ResponseEntity<ApiResponse<DroneComment>> addReview(@RequestBody DroneComment review) {
        boolean success = reviewService.addComment(review);
        DroneComment savedReview = success ? review : null;
        if (savedReview != null) {
            return ResponseEntity.ok(ApiResponse.success(savedReview));
        }
        return ResponseEntity.ok(ApiResponse.error("添加评价失败"));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<ApiResponse<List<DroneComment>>> getCommentsByProductId(@PathVariable Long productId,
            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "10") Integer size) {
        IPage<DroneComment> pageResult = reviewService.getCommentsByProductId(productId, page, size);
        List<DroneComment> reviews = pageResult.getRecords();
        return ResponseEntity.ok(ApiResponse.success(reviews));
    }

    @GetMapping("/product/{productId}/average-rating")
    public ResponseEntity<ApiResponse<Double>> getAverageRatingByProductId(@PathVariable Long productId) {
        Double averageRating = reviewService.getAverageRatingByProductId(productId);
        return ResponseEntity.ok(ApiResponse.success(averageRating));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DroneComment>> getReview(@PathVariable Long id) {
        DroneComment review = reviewService.getById(id);
        if (review != null) {
            return ResponseEntity.ok(ApiResponse.success(review));
        }
        return ResponseEntity.ok(ApiResponse.error("评价不存在"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DroneComment>> updateReview(@PathVariable Long id, @RequestBody DroneComment review) {
        review.setId(id);
        boolean updated = reviewService.updateById(review);
        if (updated) {
            DroneComment updatedReview = reviewService.getById(id);
            return ResponseEntity.ok(ApiResponse.success(updatedReview));
        }
        return ResponseEntity.ok(ApiResponse.error("更新评价失败"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteReview(@PathVariable Long id) {
        boolean deleted = reviewService.removeById(id);
        if (deleted) {
            return ResponseEntity.ok(ApiResponse.success("删除成功"));
        }
        return ResponseEntity.ok(ApiResponse.error("删除评价失败"));
    }
}