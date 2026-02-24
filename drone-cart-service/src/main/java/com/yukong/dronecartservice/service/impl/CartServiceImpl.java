package com.yukong.dronecartservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yukong.dronecommon.dto.ProductDTO;
import com.yukong.dronecommon.dto.UserDTO;
import com.yukong.dronecommon.exception.BusinessException;
import com.yukong.dronecommon.exception.UserException;
import com.yukong.dronecartservice.feign.ProductServiceFeignClient;
import com.yukong.dronecartservice.feign.UserServiceFeignClient;
import com.yukong.dronecartservice.mapper.DroneCartMapper;
import com.yukong.dronecartservice.pojo.entity.DroneCart;
import com.yukong.dronecartservice.pojo.vo.CartVO;
import com.yukong.dronecartservice.service.CartService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 购物车服务实现类
 */
@Service
public class CartServiceImpl extends ServiceImpl<DroneCartMapper, DroneCart> implements CartService {
    
    private static final Logger logger = LoggerFactory.getLogger(CartServiceImpl.class);
    
    @Autowired
    private DroneCartMapper droneCartMapper;
    
    @Autowired
    private UserServiceFeignClient userServiceFeignClient;
    
    @Autowired
    private ProductServiceFeignClient productServiceFeignClient;
    
    @Override
    public DroneCart addToCart(Long userId, Long productId, Integer quantity) {
        logger.debug("添加商品到购物车，用户ID: {}, 商品ID: {}, 数量: {}", userId, productId, quantity);
        
        validateUser(userId);
        
        ProductDTO product = productServiceFeignClient.getProductById(productId);
        logger.debug("调用商品服务返回: {}", product);
        
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        
        // 检查购物车中是否已存在该商品
        QueryWrapper<DroneCart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).eq("product_id", productId);
        DroneCart existingCart = droneCartMapper.selectOne(queryWrapper);
        
        if (existingCart != null) {
            // 如果已存在，更新数量
            existingCart.setQuantity(existingCart.getQuantity() + quantity);
            existingCart.setUpdateTime(new Date());
            droneCartMapper.updateById(existingCart);
            logger.info("更新购物车商品数量，商品ID: {}, 新数量: {}", productId, existingCart.getQuantity());
            return existingCart;
        } else {
            // 如果不存在，新增购物车项
            DroneCart cart = new DroneCart();
            cart.setUserId(userId);
            cart.setProductId(productId);
            cart.setQuantity(quantity);
            cart.setSelected(1); // 默认选中
            cart.setCreateTime(new Date());
            cart.setUpdateTime(new Date());
            droneCartMapper.insert(cart);
            logger.info("新增购物车商品，商品ID: {}, 数量: {}", productId, quantity);
            return cart;
        }
    }

    @Override
    public List<CartVO> getCartList(Long userId) {
        logger.debug("获取用户购物车列表，用户ID: {}", userId);
        
        validateUser(userId);

        // 获取购物车列表
        List<CartVO> cartList = droneCartMapper.selectCartVOList(userId);
        logger.info("购物车列表查询完成，共找到 {} 项", cartList.size());

        // 补充商品信息
        for (CartVO cart : cartList) {
            logger.debug("正在获取商品信息，商品ID: {}", cart.getProductId());
            
            ProductDTO product = getProductById(cart.getProductId());
            
            if (product != null) {
                cart.setProductName(product.getName());
                cart.setPrice(product.getPrice());
                cart.setProductImage(product.getPictures());
                // 设置skuId与productId相同，以提高与CartItemDTO的兼容性
                cart.setSkuId(cart.getProductId());
                logger.debug("已设置商品信息 - 名称: {}, 价格: {}, 图片: {}", 
                        product.getName(), product.getPrice(), product.getPictures());
            } else {
                logger.warn("商品服务返回null，商品ID: {}", cart.getProductId());
                // 设置默认值，避免null导致的序列化问题
                cart.setProductName("未知商品");
                cart.setPrice(new BigDecimal("0"));
                cart.setProductImage("");
                cart.setSkuId(cart.getProductId());
            }
        }

        return cartList;
    }
    
    @Override
    public DroneCart updateQuantity(Long cartId, Long userId, Integer quantity) {
        logger.debug("更新购物车商品数量，购物车ID: {}, 用户ID: {}, 新数量: {}", cartId, userId, quantity);
        
        DroneCart cart = droneCartMapper.selectById(cartId);
        if (cart != null && userId.equals(cart.getUserId())) {
            cart.setQuantity(quantity);
            cart.setUpdateTime(new Date());
            droneCartMapper.updateById(cart);
            logger.info("更新购物车商品数量成功，购物车ID: {}, 新数量: {}", cartId, quantity);
            return cart;
        }
        logger.warn("更新购物车商品数量失败，购物车ID: {}, 用户ID: {}", cartId, userId);
        return null;
    }
    
    @Override
    public boolean removeFromCart(Long cartId, Long userId) {
        logger.debug("从购物车移除商品，购物车ID: {}, 用户ID: {}", cartId, userId);
        
        DroneCart cart = droneCartMapper.selectById(cartId);
        if (cart != null && userId.equals(cart.getUserId())) {
            droneCartMapper.deleteById(cartId);
            logger.info("从购物车移除商品成功，购物车ID: {}", cartId);
            return true;
        }
        logger.warn("从购物车移除商品失败，购物车ID: {}, 用户ID: {}", cartId, userId);
        return false;
    }
    
    @Override
    public boolean clearCart(Long userId) {
        logger.debug("清空用户购物车，用户ID: {}", userId);
        
        validateUser(userId);
        
        QueryWrapper<DroneCart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        int count = droneCartMapper.delete(queryWrapper);
        logger.info("清空用户购物车成功，用户ID: {}, 移除商品数量: {}", userId, count);
        return true;
    }
    
    @Override
    public boolean batchRemoveFromCart(Long userId, List<Long> cartIds) {
        logger.debug("批量从购物车移除商品，用户ID: {}, 购物车ID列表: {}", userId, cartIds);
        
        validateUser(userId);
        
        QueryWrapper<DroneCart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).in("id", cartIds);
        int count = droneCartMapper.delete(queryWrapper);
        logger.info("批量从购物车移除商品成功，用户ID: {}, 移除商品数量: {}", userId, count);
        return true;
    }
    
    @Override
    public boolean selectCartItem(Long cartId, Long userId, Integer selected) {
        logger.debug("选择购物车商品，购物车ID: {}, 用户ID: {}, 选中状态: {}", cartId, userId, selected);
        
        DroneCart cart = droneCartMapper.selectById(cartId);
        if (cart != null && userId.equals(cart.getUserId())) {
            cart.setSelected(selected);
            cart.setUpdateTime(new Date());
            droneCartMapper.updateById(cart);
            logger.info("选择购物车商品成功，购物车ID: {}, 选中状态: {}", cartId, selected);
            return true;
        }
        logger.warn("选择购物车商品失败，购物车ID: {}, 用户ID: {}", cartId, userId);
        return false;
    }
    
    @Override
    public List<CartVO> getSelectedItems(Long userId) {
        logger.debug("获取用户选中的购物车商品，用户ID: {}", userId);
        
        validateUser(userId);
        
        List<CartVO> selectedItems = droneCartMapper.selectCartVOList(userId).stream()
                .filter(cart -> cart.getSelected() == 1)
                .collect(Collectors.toList());
        
        logger.info("获取用户选中的购物车商品完成，用户ID: {}, 选中商品数量: {}", userId, selectedItems.size());
        return selectedItems;
    }
    
    @Override
    public boolean selectAllItems(Long userId, Integer selected) {
        logger.debug("全选/取消全选购物车商品，用户ID: {}, 选中状态: {}", userId, selected);
        
        validateUser(userId);
        
        QueryWrapper<DroneCart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        List<DroneCart> cartItems = droneCartMapper.selectList(queryWrapper);
        
        for (DroneCart item : cartItems) {
            item.setSelected(selected);
            item.setUpdateTime(new Date());
            droneCartMapper.updateById(item);
        }
        
        logger.info("全选/取消全选购物车商品完成，用户ID: {}, 操作商品数量: {}", userId, cartItems.size());
        return true;
    }
    
    @Override
    public int getTotalQuantity(Long userId) {
        logger.debug("获取用户购物车商品总数量，用户ID: {}", userId);
        
        try {
            // 验证用户是否存在
            UserDTO user = userServiceFeignClient.getUserById(userId);
            if (user == null) {
                logger.warn("用户不存在，用户ID: {}", userId);
                return 0;
            }
        } catch (Exception e) {
            // 如果调用用户服务失败（如认证失败），记录错误但继续执行
            logger.warn("调用用户服务失败: {}", e.getMessage());
            // 这里我们仍然继续执行，因为用户ID可能是有效的，只是认证信息未传递
        }
        
        QueryWrapper<DroneCart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        List<DroneCart> cartItems = droneCartMapper.selectList(queryWrapper);
        
        int totalQuantity = cartItems.stream()
                .mapToInt(DroneCart::getQuantity)
                .sum();
        
        logger.debug("获取用户购物车商品总数量完成，用户ID: {}, 总数量: {}", userId, totalQuantity);
        return totalQuantity;
    }
    
    /**
     * 验证用户是否存在
     * @param userId 用户ID
     */
    private void validateUser(Long userId) {
        try {
            UserDTO user = userServiceFeignClient.getUserById(userId);
            if (user == null) {
                throw new UserException(UserException.USER_NOT_FOUND, "用户不存在");
            }
        } catch (Exception e) {
            // 如果调用用户服务失败，记录错误但继续执行
            logger.warn("调用用户服务失败: {}", e.getMessage());
        }
    }
    
    /**
     * 根据商品ID获取商品信息
     * @param productId 商品ID
     * @return 商品信息
     */
    private ProductDTO getProductById(Long productId) {
        try {
            return productServiceFeignClient.getProductById(productId);
        } catch (Exception e) {
            logger.warn("调用商品服务失败: {}", e.getMessage());
            return null;
        }
    }
}