package com.yukong.dronefavoriteservice.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yukong.dronecommon.dto.ApiResponse;
import com.yukong.dronefavoriteservice.pojo.vo.FavoriteVO;
import com.yukong.dronefavoriteservice.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/favorites")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @PostMapping
    public ResponseEntity<ApiResponse<String>> addFavorite(@RequestParam Long userId, @RequestParam Long spuId) {
        boolean result = favoriteService.addFavorite(userId, spuId);
        if (result) {
            return ResponseEntity.ok(ApiResponse.success("添加收藏成功"));
        }
        return ResponseEntity.ok(ApiResponse.error("添加收藏失败"));
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse<String>> removeFavorite(@RequestParam Long userId, @RequestParam Long spuId) {
        boolean result = favoriteService.removeFavorite(userId, spuId);
        if (result) {
            return ResponseEntity.ok(ApiResponse.success("取消收藏成功"));
        }
        return ResponseEntity.ok(ApiResponse.error("取消收藏失败"));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<Object>> getFavoritesByUser(@PathVariable Long userId,
            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "10") Integer size) {
        IPage<FavoriteVO> favoritePage = favoriteService.getFavoritesByUser(userId, page, size);
        // 创建分页结果对象
        Map<String, Object> result = new HashMap<>();
        result.put("records", favoritePage.getRecords());
        result.put("total", favoritePage.getTotal());
        result.put("current", favoritePage.getCurrent());
        result.put("size", favoritePage.getSize());
        result.put("pages", favoritePage.getPages());
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/check")
    public ResponseEntity<ApiResponse<Boolean>> isFavorite(@RequestParam Long userId, @RequestParam Long spuId) {
        boolean isFavorite = favoriteService.isFavorite(userId, spuId);
        return ResponseEntity.ok(ApiResponse.success(isFavorite));
    }

    @DeleteMapping("/batch")
    public ResponseEntity<ApiResponse<String>> batchRemoveFavorites(@RequestParam Long userId, @RequestParam List<Long> spuIds) {
        boolean result = favoriteService.batchRemoveFavorites(userId, spuIds.toArray(new Long[0]));
        if (result) {
            return ResponseEntity.ok(ApiResponse.success("批量取消收藏成功"));
        }
        return ResponseEntity.ok(ApiResponse.error("批量取消收藏失败"));
    }
}