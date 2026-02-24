package com.yukong.droneinventoryservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yukong.droneinventoryservice.pojo.entity.DroneSkuStock;
import java.util.List;

public interface InventoryService extends IService<DroneSkuStock> {
    
    /**
     * 保存库存信息
     * @param skuStock SKU库存信息
     * @return 保存后的库存信息
     */
    DroneSkuStock saveSkuStock(DroneSkuStock skuStock);
    
    /**
     * 根据SKU ID获取库存信息
     * @param skuId SKU ID
     * @return 库存信息
     */
    DroneSkuStock getSkuStockBySkuId(Long skuId);
    
    /**
     * 获取所有库存信息
     * @return 库存信息列表
     */
    List<DroneSkuStock> getAllSkuStocks();
    
    /**
     * 更新库存信息
     * @param skuId SKU ID
     * @param skuStock SKU库存信息
     * @return 是否更新成功
     */
    boolean updateSkuStock(Long skuId, DroneSkuStock skuStock);
    
    /**
     * 删除库存信息
     * @param skuId SKU ID
     * @return 是否删除成功
     */
    boolean deleteSkuStock(Long skuId);
    
    /**
     * 获取SKU库存
     * @param skuId SKU ID
     * @return 库存信息
     */
    DroneSkuStock getSkuStock(Long skuId);
    
    /**
     * 扣减库存
     * @param skuId SKU ID
     * @param quantity 扣减数量
     * @param orderId 订单ID
     * @param operator 操作人
     * @param remark 备注
     * @return 是否扣减成功
     */
    boolean decreaseStock(Long skuId, Integer quantity, Long orderId, String operator, String remark);
    
    /**
     * 增加库存
     * @param skuId SKU ID
     * @param quantity 增加数量
     * @param orderId 订单ID
     * @param operator 操作人
     * @param remark 备注
     * @return 是否增加成功
     */
    boolean increaseStock(Long skuId, Integer quantity, Long orderId, String operator, String remark);
    
    /**
     * 设置库存预警阈值
     * @param skuId SKU ID
     * @param threshold 阈值
     * @return 是否设置成功
     */
    boolean setStockThreshold(Long skuId, Integer threshold);
    
    /**
     * 检查库存是否充足
     * @param skuId SKU ID
     * @param quantity 需要的数量
     * @return 是否充足
     */
    boolean checkStockAvailability(Long skuId, Integer quantity);
    
    /**
     * 锁定库存（用于下单时临时锁定）
     * @param skuId SKU ID
     * @param quantity 锁定数量
     * @param orderId 订单ID
     * @param operator 操作人
     * @param remark 备注
     * @return 是否锁定成功
     */
    boolean lockStock(Long skuId, Integer quantity, Long orderId, String operator, String remark);
    
    /**
     * 解锁库存（用于取消订单时释放锁定的库存）
     * @param skuId SKU ID
     * @param quantity 解锁数量
     * @param orderId 订单ID
     * @param operator 操作人
     * @param remark 备注
     * @return 是否解锁成功
     */
    boolean unlockStock(Long skuId, Integer quantity, Long orderId, String operator, String remark);
    
    /**
     * 获取低库存商品列表
     * @return 低库存商品列表
     */
    // List<DroneSkuStock> getLowStockItems();
}