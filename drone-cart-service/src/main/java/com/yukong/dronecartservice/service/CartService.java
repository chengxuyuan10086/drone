package com.yukong.dronecartservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yukong.dronecartservice.pojo.entity.DroneCart;
import com.yukong.dronecartservice.pojo.vo.CartVO;

import java.util.List;

public interface CartService extends IService<DroneCart> {
    
    /**
     * 添加商品到购物车
     * @param userId 用户ID
     * @param skuId SKU ID
     * @param quantity 数量
     * @return 购物车项
     */
    DroneCart addToCart(Long userId, Long skuId, Integer quantity);
    
    /**
     * 获取用户购物车列表
     * @param userId 用户ID
     * @return 购物车列表
     */
    List<CartVO> getCartList(Long userId);
    
    /**
     * 更新购物车商品数量
     * @param cartId 购物车项ID
     * @param userId 用户ID
     * @param quantity 新数量
     * @return 更新后的购物车项
     */
    DroneCart updateQuantity(Long cartId, Long userId, Integer quantity);
    
    /**
     * 从购物车删除商品
     * @param cartId 购物车项ID
     * @param userId 用户ID
     * @return 是否删除成功
     */
    boolean removeFromCart(Long cartId, Long userId);
    
    /**
     * 清空用户购物车
     * @param userId 用户ID
     * @return 是否清空成功
     */
    boolean clearCart(Long userId);
    
    /**
     * 批量删除购物车项
     * @param userId 用户ID
     * @param cartIds 购物车项ID列表
     * @return 是否删除成功
     */
    boolean batchRemoveFromCart(Long userId, List<Long> cartIds);
    
    /**
     * 选中/取消选中购物车项
     * @param cartId 购物车项ID
     * @param userId 用户ID
     * @param selected 是否选中
     * @return 是否更新成功
     */
    boolean selectCartItem(Long cartId, Long userId, Integer selected);
    
    /**
     * 获取用户选中的购物车项
     * @param userId 用户ID
     * @return 选中的购物车项列表
     */
    List<CartVO> getSelectedItems(Long userId);
    
    /**
     * 全选/取消全选购物车项
     * @param userId 用户ID
     * @param selected 是否选中
     * @return 是否更新成功
     */
    boolean selectAllItems(Long userId, Integer selected);
    
    /**
     * 获取购物车商品总数
     * @param userId 用户ID
     * @return 商品总数
     */
    int getTotalQuantity(Long userId);
}