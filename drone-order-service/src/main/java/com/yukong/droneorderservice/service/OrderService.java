package com.yukong.droneorderservice.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yukong.dronecommon.dto.UserDTO;
import com.yukong.droneorderservice.pojo.entity.DroneOrder;
import com.yukong.droneorderservice.pojo.vo.OrderVO;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface OrderService {

    /**
     * 创建订单
     */
    @Transactional
    DroneOrder createOrder(Long userId, List<Long> cartIds, String shippingAddress, String consignee, String phone, String note);

    /**
     * 获取用户订单列表
     */
    IPage<DroneOrder> getUserOrders(Long userId, Page<DroneOrder> page);

    /**
     * 获取订单详情
     */
    DroneOrder getOrderDetail(Long orderId);

    /**
     * 取消订单
     */
    boolean cancelOrder(Long orderId, Long userId);

    /**
     * 删除订单
     */
    boolean deleteOrder(Long orderId, Long userId);

    /**
     * 根据状态获取用户订单
     */
    IPage<DroneOrder> getOrdersByStatus(Long userId, Integer status, Page<DroneOrder> page);

    /**
     * 确认收货
     */
    boolean confirmReceipt(Long orderId, Long userId);

    /**
     * 获取用户最近的订单
     */
    List<DroneOrder> getRecentOrders(Long userId, Integer size);

    /**
     * 获取订单列表
     */
    IPage<OrderVO> getOrderList(Long userId, Integer page, Integer size);

    /**
     * 根据状态获取订单列表
     */
    IPage<OrderVO> getOrdersByStatus(Long userId, Integer status, Integer page, Integer size);

    /**
     * 获取最近订单
     */
    List<OrderVO> getRecentOrders(Long userId, int size);

    /**
     * 获取用户信息
     */
    UserDTO getUserInfo(Long userId);

    /**
     * 处理支付
     */
    boolean processPayment(Long orderId, Integer paymentType);

    /**
     * 处理发货
     */
    boolean processShipping(Long orderId, String shippingCompany, String trackingNumber);

    /**
     * 根据支付ID更新订单状态
     */
    DroneOrder updateOrderStatusByPaymentId(Long paymentId, Integer status);

    /**
     * 根据ID获取订单
     */
    DroneOrder getById(Long orderId);

    // 新增：处理支付成功的订单
    boolean handlePaymentSuccess(Long orderId, String transactionId);

    // 新增：获取订单统计信息
    Object getOrderStatistics(Long userId);

    // 新增：更新订单物流信息
    boolean updateLogisticsInfo(Long orderId, String shippingCompany, String trackingNumber);

    // 新增：获取订单列表（带搜索条件）
    IPage<DroneOrder> getOrdersWithConditions(Long userId, Integer status, String orderNo, Page<DroneOrder> page);
    
    /**
     * 申请退款
     */
    boolean applyRefund(Long orderId, Long userId, String reason);
    
    /**
     * 处理退款
     */
    boolean processRefund(Long orderId, Integer refundStatus);
    
    /**
     * 关闭订单
     */
    boolean closeOrder(Long orderId, Long userId);
}