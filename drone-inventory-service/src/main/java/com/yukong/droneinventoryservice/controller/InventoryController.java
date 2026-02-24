package com.yukong.droneinventoryservice.controller;

import com.yukong.dronecommon.dto.ApiResponse;
import com.yukong.droneinventoryservice.pojo.entity.DroneSkuStock;
import com.yukong.droneinventoryservice.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    @PostMapping
    public ResponseEntity<ApiResponse<DroneSkuStock>> addInventory(@RequestBody DroneSkuStock inventory) {
        DroneSkuStock savedInventory = inventoryService.saveSkuStock(inventory);
        return ResponseEntity.ok(ApiResponse.success(savedInventory));
    }

    @GetMapping("/{skuId}")
    public ResponseEntity<ApiResponse<DroneSkuStock>> getInventory(@PathVariable Long skuId) {
        DroneSkuStock inventory = inventoryService.getSkuStockBySkuId(skuId);
        if (inventory != null) {
            return ResponseEntity.ok(ApiResponse.success(inventory));
        }
        return ResponseEntity.ok(ApiResponse.error("库存信息不存在"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<DroneSkuStock>>> getAllInventories() {
        List<DroneSkuStock> inventories = inventoryService.getAllSkuStocks();
        return ResponseEntity.ok(ApiResponse.success(inventories));
    }

    @PutMapping("/{skuId}")
    public ResponseEntity<ApiResponse<DroneSkuStock>> updateInventory(@PathVariable Long skuId, @RequestBody DroneSkuStock inventory) {
        inventory.setSkuId(skuId);
        boolean updated = inventoryService.updateSkuStock(skuId, inventory);
        if (updated) {
            DroneSkuStock updatedInventory = inventoryService.getSkuStockBySkuId(skuId);
            return ResponseEntity.ok(ApiResponse.success(updatedInventory));
        }
        return ResponseEntity.ok(ApiResponse.error("更新库存信息失败"));
    }

    @DeleteMapping("/{skuId}")
    public ResponseEntity<ApiResponse<String>> deleteInventory(@PathVariable Long skuId) {
        boolean deleted = inventoryService.deleteSkuStock(skuId);
        if (deleted) {
            return ResponseEntity.ok(ApiResponse.success("删除成功"));
        }
        return ResponseEntity.ok(ApiResponse.error("删除库存信息失败"));
    }
    
    @GetMapping("/check/{skuId}")
    public Boolean checkInventory(@PathVariable Long skuId, @RequestParam Integer quantity) {
        return inventoryService.checkStockAvailability(skuId, quantity);
    }
    
    @PutMapping("/deduct/{skuId}")
    public Boolean deductInventory(@PathVariable Long skuId, @RequestParam Integer quantity) {
        // 实际扣减库存
        // 这里需要一个订单ID，使用系统生成的临时ID或者传入参数
        // 为了兼容现有调用，我们使用默认值
        return inventoryService.decreaseStock(skuId, quantity, 0L, "system", "order processing");
    }
}