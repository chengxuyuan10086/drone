package com.yukong.droneorderservice.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yukong.dronecommon.dto.ApiResponse;
import com.yukong.droneorderservice.pojo.entity.DroneOrder;
import com.yukong.droneorderservice.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    public ResponseEntity<ApiResponse<DroneOrder>> createOrder(
            @RequestParam Long userId,
            @RequestParam List<Long> cartIds,
            @RequestParam String shippingAddress,
            @RequestParam String consignee,
            @RequestParam String phone,
            @RequestParam(required = false) String note) {
        DroneOrder order = orderService.createOrder(userId, cartIds, shippingAddress, consignee, phone, note);
        if (order != null) {
            return ResponseEntity.ok(ApiResponse.success(order));
        }
        return ResponseEntity.ok(ApiResponse.error("创建订单失败"));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse<DroneOrder>> getOrder(@PathVariable Long orderId) {
        DroneOrder order = orderService.getById(orderId);
        if (order != null) {
            return ResponseEntity.ok(ApiResponse.success(order));
        }
        return ResponseEntity.ok(ApiResponse.error("订单不存在"));
    }

    @GetMapping("/detail/{orderId}")
    public ResponseEntity<ApiResponse<DroneOrder>> getOrderDetail(@PathVariable Long orderId) {
        DroneOrder order = orderService.getOrderDetail(orderId);
        if (order != null) {
            return ResponseEntity.ok(ApiResponse.success(order));
        }
        return ResponseEntity.ok(ApiResponse.error("订单详情不存在"));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<IPage<DroneOrder>>> getUserOrders(
            @PathVariable Long userId,
            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "10") Integer size) {
        Page<DroneOrder> pageParam = new Page<>(page, size);
        IPage<DroneOrder> orders = orderService.getUserOrders(userId, pageParam);
        return ResponseEntity.ok(ApiResponse.success(orders));
    }

    @PutMapping("/cancel/{orderId}")
    public ResponseEntity<ApiResponse<String>> cancelOrder(@PathVariable Long orderId, @RequestParam Long userId) {
        boolean result = orderService.cancelOrder(orderId, userId);
        if (result) {
            return ResponseEntity.ok(ApiResponse.success("订单取消成功"));
        }
        return ResponseEntity.ok(ApiResponse.error("订单取消失败"));
    }

    @DeleteMapping("/{orderId}")
    public ResponseEntity<ApiResponse<String>> deleteOrder(@PathVariable Long orderId, @RequestParam Long userId) {
        boolean result = orderService.deleteOrder(orderId, userId);
        if (result) {
            return ResponseEntity.ok(ApiResponse.success("订单删除成功"));
        }
        return ResponseEntity.ok(ApiResponse.error("订单删除失败"));
    }

    @GetMapping("/status/{userId}")
    public ResponseEntity<ApiResponse<IPage<DroneOrder>>> getOrdersByStatus(
            @PathVariable Long userId,
            @RequestParam Integer status,
            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "10") Integer size) {
        Page<DroneOrder> pageParam = new Page<>(page, size);
        IPage<DroneOrder> orders = orderService.getOrdersByStatus(userId, status, pageParam);
        return ResponseEntity.ok(ApiResponse.success(orders));
    }

    @PutMapping("/confirm/{orderId}")
    public ResponseEntity<ApiResponse<String>> confirmReceipt(@PathVariable Long orderId, @RequestParam Long userId) {
        boolean result = orderService.confirmReceipt(orderId, userId);
        if (result) {
            return ResponseEntity.ok(ApiResponse.success("确认收货成功"));
        }
        return ResponseEntity.ok(ApiResponse.error("确认收货失败"));
    }

    @GetMapping("/recent/{userId}")
    public ResponseEntity<ApiResponse<List<DroneOrder>>> getRecentOrders(@PathVariable Long userId, @RequestParam(value = "size", required = false, defaultValue = "5") Integer size) {
        List<DroneOrder> orders = orderService.getRecentOrders(userId, size);
        return ResponseEntity.ok(ApiResponse.success(orders));
    }
    
    // 新增：处理支付成功的回调
    @PutMapping("/payment-success/{orderId}")
    public ResponseEntity<ApiResponse<String>> handlePaymentSuccess(
            @PathVariable Long orderId, 
            @RequestParam String transactionId) {
        boolean result = orderService.handlePaymentSuccess(orderId, transactionId);
        if (result) {
            return ResponseEntity.ok(ApiResponse.success("订单支付状态更新成功"));
        }
        return ResponseEntity.ok(ApiResponse.error("订单支付状态更新失败"));
    }
    
    // 新增：获取订单统计信息
    @GetMapping("/statistics/{userId}")
    public ResponseEntity<ApiResponse<Object>> getOrderStatistics(@PathVariable Long userId) {
        Object statistics = orderService.getOrderStatistics(userId);
        return ResponseEntity.ok(ApiResponse.success(statistics));
    }
    
    // 新增：更新物流信息
    @PutMapping("/logistics/{orderId}")
    public ResponseEntity<ApiResponse<String>> updateLogisticsInfo(
            @PathVariable Long orderId,
            @RequestParam String shippingCompany,
            @RequestParam String trackingNumber) {
        boolean result = orderService.updateLogisticsInfo(orderId, shippingCompany, trackingNumber);
        if (result) {
            return ResponseEntity.ok(ApiResponse.success("物流信息更新成功"));
        }
        return ResponseEntity.ok(ApiResponse.error("物流信息更新失败"));
    }
    
    // 新增：带条件查询订单
    @GetMapping("/search/{userId}")
    public ResponseEntity<ApiResponse<IPage<DroneOrder>>> getOrdersWithConditions(
            @PathVariable Long userId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String orderNo,
            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "10") Integer size) {
        Page<DroneOrder> pageParam = new Page<>(page, size);
        IPage<DroneOrder> orders = orderService.getOrdersWithConditions(userId, status, orderNo, pageParam);
        return ResponseEntity.ok(ApiResponse.success(orders));
    }
    
    // 新增：申请退款
    @PutMapping("/refund/apply/{orderId}")
    public ResponseEntity<ApiResponse<String>> applyRefund(
            @PathVariable Long orderId,
            @RequestParam Long userId,
            @RequestParam String reason) {
        boolean result = orderService.applyRefund(orderId, userId, reason);
        if (result) {
            return ResponseEntity.ok(ApiResponse.success("申请退款成功"));
        }
        return ResponseEntity.ok(ApiResponse.error("申请退款失败"));
    }
    
    // 新增：处理退款
    @PutMapping("/refund/process/{orderId}")
    public ResponseEntity<ApiResponse<String>> processRefund(
            @PathVariable Long orderId,
            @RequestParam Integer refundStatus) {
        boolean result = orderService.processRefund(orderId, refundStatus);
        if (result) {
            return ResponseEntity.ok(ApiResponse.success("处理退款成功"));
        }
        return ResponseEntity.ok(ApiResponse.error("处理退款失败"));
    }
    
    // 新增：关闭订单
    @PutMapping("/close/{orderId}")
    public ResponseEntity<ApiResponse<String>> closeOrder(
            @PathVariable Long orderId,
            @RequestParam Long userId) {
        boolean result = orderService.closeOrder(orderId, userId);
        if (result) {
            return ResponseEntity.ok(ApiResponse.success("关闭订单成功"));
        }
        return ResponseEntity.ok(ApiResponse.error("关闭订单失败"));
    }
}