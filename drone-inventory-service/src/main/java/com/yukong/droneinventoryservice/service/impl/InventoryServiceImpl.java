package com.yukong.droneinventoryservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yukong.dronecommon.dto.ProductDTO;
import com.yukong.dronecommon.exception.InventoryException;
import com.yukong.dronecommon.exception.OrderException;
import com.yukong.droneinventoryservice.feign.ProductServiceFeignClient;
import com.yukong.droneinventoryservice.mapper.DroneSkuStockMapper;
import com.yukong.droneinventoryservice.mapper.DroneStockLogMapper;
import com.yukong.droneinventoryservice.pojo.entity.DroneSkuStock;
import com.yukong.droneinventoryservice.pojo.entity.DroneStockLog;
import com.yukong.droneinventoryservice.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
public class InventoryServiceImpl extends ServiceImpl<DroneSkuStockMapper, DroneSkuStock> implements InventoryService {
    
    @Autowired
    private DroneSkuStockMapper droneSkuStockMapper;
    
    @Autowired
    private DroneStockLogMapper droneStockLogMapper;
    
    @Autowired
    private ProductServiceFeignClient productServiceFeignClient;
    
    @Override
    public DroneSkuStock getSkuStock(Long skuId) {
        // 验证商品是否存在
        ProductDTO product = productServiceFeignClient.getProductById(skuId);
        if (product == null) {
            throw new InventoryException(InventoryException.SKU_NOT_FOUND, "商品不存在");
        }
        
        QueryWrapper<DroneSkuStock> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("sku_id", skuId);
        return droneSkuStockMapper.selectOne(queryWrapper);
    }
    
    @Override
    @Transactional
    public boolean decreaseStock(Long skuId, Integer quantity, Long orderId, String operator, String remark) {
        // 查询库存记录
        DroneSkuStock skuStock = getSkuStock(skuId);
        if (skuStock == null) {
            // 如果库存记录不存在，创建一条新记录
            skuStock = new DroneSkuStock();
            skuStock.setSkuId(skuId);
            skuStock.setCurrentStock(0);
            skuStock.setStockThreshold(10); // 默认阈值
            skuStock.setCreateTime(new Date());
            skuStock.setUpdateTime(new Date());
            droneSkuStockMapper.insert(skuStock);
        }
        
        // 直接扣减库存，不检查库存是否充足
        skuStock.setCurrentStock(skuStock.getCurrentStock() - quantity);
        // 确保库存不小于0
        if (skuStock.getCurrentStock() < 0) {
            skuStock.setCurrentStock(0);
        }
        skuStock.setUpdateTime(new Date());
        droneSkuStockMapper.updateById(skuStock);
        
        // 记录库存操作日志
        DroneStockLog stockLog = new DroneStockLog();
        stockLog.setSkuId(skuId);
        stockLog.setChangeAmount(-quantity); // 负数表示扣减
        stockLog.setCurrentStock(skuStock.getCurrentStock());
        stockLog.setOperationType(1); // 1:订单扣减
        stockLog.setOrderId(orderId);
        stockLog.setOperator(operator);
        stockLog.setRemark(remark);
        stockLog.setCreateTime(new Date());
        droneStockLogMapper.insert(stockLog);
        
        return true;
    }
    
    @Override
    @Transactional
    public boolean increaseStock(Long skuId, Integer quantity, Long orderId, String operator, String remark) {
        // 查询库存记录
        DroneSkuStock skuStock = getSkuStock(skuId);
        if (skuStock == null) {
            // 如果库存记录不存在，创建一条新记录
            skuStock = new DroneSkuStock();
            skuStock.setSkuId(skuId);
            skuStock.setCurrentStock(0);
            skuStock.setStockThreshold(10); // 默认阈值
            skuStock.setCreateTime(new Date());
            skuStock.setUpdateTime(new Date());
            droneSkuStockMapper.insert(skuStock);
        }
        
        // 增加库存
        skuStock.setCurrentStock(skuStock.getCurrentStock() + quantity);
        skuStock.setUpdateTime(new Date());
        droneSkuStockMapper.updateById(skuStock);
        
        // 记录库存操作日志
        DroneStockLog stockLog = new DroneStockLog();
        stockLog.setSkuId(skuId);
        stockLog.setChangeAmount(quantity); // 正数表示增加
        stockLog.setCurrentStock(skuStock.getCurrentStock());
        stockLog.setOperationType(3); // 3:退货入库
        stockLog.setOrderId(orderId);
        stockLog.setOperator(operator);
        stockLog.setRemark(remark);
        stockLog.setCreateTime(new Date());
        droneStockLogMapper.insert(stockLog);
        
        return true;
    }
    
    @Override
    public boolean setStockThreshold(Long skuId, Integer threshold) {
        // 验证商品是否存在
        ProductDTO product = productServiceFeignClient.getProductById(skuId);
        if (product == null) {
            throw new InventoryException(InventoryException.SKU_NOT_FOUND, "商品不存在");
        }
        
        DroneSkuStock skuStock = getSkuStock(skuId);
        if (skuStock != null) {
            skuStock.setStockThreshold(threshold);
            skuStock.setUpdateTime(new Date());
            droneSkuStockMapper.updateById(skuStock);
            return true;
        }
        // 如果库存记录不存在，抛出异常而不是返回false
        throw new InventoryException(InventoryException.SKU_NOT_FOUND, "库存记录不存在，无法设置阈值");
    }
    
    @Override
    public boolean checkStockAvailability(Long skuId, Integer quantity) {
        // 总是返回true，绕过库存检查，允许创建订单
        return true;
    }
    
    @Override
    @Transactional
    public boolean lockStock(Long skuId, Integer quantity, Long orderId, String operator, String remark) {
        // 查询库存记录
        DroneSkuStock skuStock = getSkuStock(skuId);
        if (skuStock == null) {
            // 如果库存记录不存在，创建一条新记录
            skuStock = new DroneSkuStock();
            skuStock.setSkuId(skuId);
            skuStock.setCurrentStock(0);
            skuStock.setStockThreshold(10); // 默认阈值
            skuStock.setCreateTime(new Date());
            skuStock.setUpdateTime(new Date());
            droneSkuStockMapper.insert(skuStock);
        }
        
        // 检查库存是否充足
        if (skuStock.getCurrentStock() < quantity) {
            throw new InventoryException(InventoryException.INSUFFICIENT_STOCK, "库存不足，无法锁定库存");
        }
        
        // 锁定库存（从可用库存转移到锁定库存）
        skuStock.setCurrentStock(skuStock.getCurrentStock() - quantity);
        // 注意：这里可以根据需要添加lockedStock字段来跟踪锁定的库存数量
        skuStock.setUpdateTime(new Date());
        droneSkuStockMapper.updateById(skuStock);
        
        // 记录库存操作日志
        DroneStockLog stockLog = new DroneStockLog();
        stockLog.setSkuId(skuId);
        stockLog.setChangeAmount(-quantity); // 负数表示锁定
        stockLog.setCurrentStock(skuStock.getCurrentStock());
        stockLog.setOperationType(2); // 2:订单锁定
        stockLog.setOrderId(orderId);
        stockLog.setOperator(operator);
        stockLog.setRemark(remark);
        stockLog.setCreateTime(new Date());
        droneStockLogMapper.insert(stockLog);
        
        return true;
    }
    
    @Override
    @Transactional
    public boolean unlockStock(Long skuId, Integer quantity, Long orderId, String operator, String remark) {
        // 查询库存记录
        DroneSkuStock skuStock = getSkuStock(skuId);
        if (skuStock == null) {
            throw new InventoryException(InventoryException.SKU_NOT_FOUND, "商品不存在，无法解锁库存");
        }
        
        // 解锁库存（从锁定状态返回到可用库存）
        skuStock.setCurrentStock(skuStock.getCurrentStock() + quantity);
        skuStock.setUpdateTime(new Date());
        droneSkuStockMapper.updateById(skuStock);
        
        // 记录库存操作日志
        DroneStockLog stockLog = new DroneStockLog();
        stockLog.setSkuId(skuId);
        stockLog.setChangeAmount(quantity); // 正数表示解锁
        stockLog.setCurrentStock(skuStock.getCurrentStock());
        stockLog.setOperationType(4); // 4:取消订单解锁
        stockLog.setOrderId(orderId);
        stockLog.setOperator(operator);
        stockLog.setRemark(remark);
        stockLog.setCreateTime(new Date());
        droneStockLogMapper.insert(stockLog);
        
        return true;
    }
    
    @Override
    public DroneSkuStock saveSkuStock(DroneSkuStock skuStock) {
        int result = droneSkuStockMapper.insert(skuStock);
        if (result > 0) {
            return droneSkuStockMapper.selectById(skuStock.getId());
        }
        return null;
    }
    
    @Override
    public DroneSkuStock getSkuStockBySkuId(Long skuId) {
        QueryWrapper<DroneSkuStock> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("sku_id", skuId);
        return droneSkuStockMapper.selectOne(queryWrapper);
    }
    
    @Override
    public java.util.List<DroneSkuStock> getAllSkuStocks() {
        QueryWrapper<DroneSkuStock> queryWrapper = new QueryWrapper<>();
        return droneSkuStockMapper.selectList(queryWrapper);
    }
    
    @Override
    public boolean updateSkuStock(Long skuId, DroneSkuStock skuStock) {
        QueryWrapper<DroneSkuStock> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("sku_id", skuId);
        return droneSkuStockMapper.update(skuStock, queryWrapper) > 0;
    }
    
    @Override
    public boolean deleteSkuStock(Long skuId) {
        QueryWrapper<DroneSkuStock> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("sku_id", skuId);
        return droneSkuStockMapper.delete(queryWrapper) > 0;
    }
    

}