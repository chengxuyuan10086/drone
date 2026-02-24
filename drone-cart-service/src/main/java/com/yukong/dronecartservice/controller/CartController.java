package com.yukong.dronecartservice.controller;

import com.yukong.dronecommon.dto.ApiResponse;
import com.yukong.dronecartservice.pojo.dto.AddToCartDTO;
import com.yukong.dronecartservice.pojo.dto.SelectCartItemDTO;
import com.yukong.dronecartservice.pojo.dto.UpdateQuantityDTO;
import com.yukong.dronecartservice.pojo.entity.DroneCart;
import com.yukong.dronecartservice.pojo.vo.CartVO;
import com.yukong.dronecartservice.service.CartService;
import com.yukong.dronecommon.dto.CartItemDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/carts")
public class CartController {
    
    @Autowired
    private CartService cartService;
    
    /**
     * 添加商品到购物车
     */
    @PostMapping
    public ResponseEntity<ApiResponse<DroneCart>> addToCart(@RequestBody AddToCartDTO addToCartDTO) {
        DroneCart cart = cartService.addToCart(
            addToCartDTO.getUserId(), 
            addToCartDTO.getProductId(),
            addToCartDTO.getQuantity()
        );
        return ResponseEntity.ok(ApiResponse.success(cart));
    }
    
    /**
     * 获取用户购物车列表
     */
    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<List<CartVO>>> getCartList(@PathVariable Long userId) {
        List<CartVO> cartList = cartService.getCartList(userId);
        return ResponseEntity.ok(ApiResponse.success(cartList));
    }
    
    /**
     * 为服务间调用提供CartItemDTO列表
     * @param userId 用户ID
     * @return 购物车项列表
     */
    @GetMapping("/items/{userId}")
    public List<CartItemDTO> getCartItemsByUserId(@PathVariable Long userId) {
        try {
            List<CartVO> cartVOList = cartService.getCartList(userId);
            // 将CartVO转换为CartItemDTO
            return cartVOList.stream()
                .filter(cartVO -> cartVO != null) // 过滤null值
                .map(this::convertToCartItemDTO)
                .collect(java.util.stream.Collectors.toList());
        } catch (Exception e) {
            System.out.println("获取购物车项时发生异常: " + e.getMessage());
            e.printStackTrace();
            // 发生异常时返回空列表而不是错误，避免Feign解码错误
            return new java.util.ArrayList<>();
        }
    }
    
    private CartItemDTO convertToCartItemDTO(CartVO cartVO) {
        CartItemDTO dto = new CartItemDTO();
        dto.setId(cartVO.getId());
        dto.setUserId(cartVO.getUserId());
        // 使用productId作为skuId，因为目前系统中这两者是一样的
        dto.setSkuId(cartVO.getProductId());
        // 安全处理可能为null的字段
        dto.setProductName(cartVO.getProductName() != null ? cartVO.getProductName() : "");
        dto.setProductImage(cartVO.getProductImage() != null ? cartVO.getProductImage() : "");
        dto.setPrice(cartVO.getPrice() != null ? cartVO.getPrice() : new BigDecimal("0"));
        dto.setQuantity(cartVO.getQuantity() != null ? cartVO.getQuantity() : 0);
        // 处理可能为null的时间字段
        dto.setCreateTime(cartVO.getCreateTime() != null ? cartVO.getCreateTime() : null);
        dto.setUpdateTime(cartVO.getUpdateTime() != null ? cartVO.getUpdateTime() : null);
        return dto;
    }
    
    /**
     * 更新购物车商品数量
     */
    @PutMapping("/{cartId}")
    public ResponseEntity<ApiResponse<DroneCart>> updateQuantity(
            @PathVariable Long cartId,
            @RequestBody UpdateQuantityDTO updateQuantityDTO) {
        DroneCart cart = cartService.updateQuantity(
            cartId, 
            updateQuantityDTO.getUserId(), 
            updateQuantityDTO.getQuantity()
        );
        if (cart != null) {
            return ResponseEntity.ok(ApiResponse.success(cart));
        }
        return ResponseEntity.ok(ApiResponse.error("更新购物车商品数量失败"));
    }
    
    /**
     * 从购物车删除商品
     */
    @DeleteMapping("/{cartId}")
    public ResponseEntity<ApiResponse<String>> removeFromCart(
            @PathVariable Long cartId,
            @RequestParam Long userId) {
        boolean result = cartService.removeFromCart(cartId, userId);
        if (result) {
            return ResponseEntity.ok(ApiResponse.success("删除成功"));
        }
        return ResponseEntity.ok(ApiResponse.error("删除失败"));
    }
    
    /**
     * 批量删除购物车项
     */
    @DeleteMapping("/batch")
    public ResponseEntity<ApiResponse<String>> batchRemoveFromCart(
            @RequestParam Long userId,
            @RequestParam List<Long> cartIds) {
        boolean result = cartService.batchRemoveFromCart(userId, cartIds);
        if (result) {
            return ResponseEntity.ok(ApiResponse.success("批量删除成功"));
        }
        return ResponseEntity.ok(ApiResponse.error("批量删除失败"));
    }
    
    /**
     * 清空用户购物车
     */
    @DeleteMapping("/clear/{userId}")
    public ResponseEntity<ApiResponse<String>> clearCart(@PathVariable Long userId) {
        boolean result = cartService.clearCart(userId);
        if (result) {
            return ResponseEntity.ok(ApiResponse.success("清空购物车成功"));
        }
        return ResponseEntity.ok(ApiResponse.error("清空购物车失败"));
    }
    
    /**
     * 选中/取消选中购物车项
     */
    @PutMapping("/{cartId}/select")
    public ResponseEntity<ApiResponse<String>> selectCartItem(
            @PathVariable Long cartId,
            @RequestBody SelectCartItemDTO selectCartItemDTO) {
        boolean result = cartService.selectCartItem(
            cartId, 
            selectCartItemDTO.getUserId(), 
            selectCartItemDTO.getSelected()
        );
        if (result) {
            return ResponseEntity.ok(ApiResponse.success("更新成功"));
        }
        return ResponseEntity.ok(ApiResponse.error("更新失败"));
    }
    
    /**
     * 全选/取消全选购物车项
     */
    @PutMapping("/select-all/{userId}")
    public ResponseEntity<ApiResponse<String>> selectAllItems(
            @PathVariable Long userId,
            @RequestParam(value = "selected", required = false, defaultValue = "1") Integer selected) {
        boolean result = cartService.selectAllItems(userId, selected);
        if (result) {
            return ResponseEntity.ok(ApiResponse.success("更新成功"));
        }
        return ResponseEntity.ok(ApiResponse.error("更新失败"));
    }
    
    /**
     * 获取购物车商品总数
     */
    @GetMapping("/total-quantity/{userId}")
    public ResponseEntity<ApiResponse<Integer>> getTotalQuantity(@PathVariable Long userId) {
        System.out.println("999807-CartController-getTotalQuantity-收到请求，用户ID: " + userId);
        System.out.println("999807-CartController-getTotalQuantity-请求头Authorization: " + getRequestHeader("Authorization"));
        int totalQuantity = cartService.getTotalQuantity(userId);
        System.out.println("999807-CartController-getTotalQuantity-返回结果: " + totalQuantity);
        return ResponseEntity.ok(ApiResponse.success(totalQuantity));
    }
    
    private String getRequestHeader(String headerName) {
        try {
            return ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
                .getRequest().getHeader(headerName);
        } catch (Exception e) {
            return "无法获取请求头";
        }
    }
}