package com.yukong.droneorderservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yukong.dronecommon.constant.OrderStatusEnum;
import com.yukong.dronecommon.dto.ApiResponse;
import com.yukong.dronecommon.dto.CartItemDTO;
import com.yukong.droneorderservice.feign.CartServiceFeignClient;
import com.yukong.droneorderservice.feign.InventoryServiceFeignClient;
import com.yukong.droneorderservice.feign.PaymentServiceFeignClient;
import com.yukong.droneorderservice.mapper.DroneOrderItemMapper;
import com.yukong.droneorderservice.mapper.DroneOrderMapper;
import com.yukong.droneorderservice.pojo.entity.DroneOrder;
import com.yukong.droneorderservice.pojo.entity.DroneOrderItem;
import com.yukong.droneorderservice.pojo.vo.OrderDetailVO;
import com.yukong.droneorderservice.pojo.vo.OrderVO;
import com.yukong.droneorderservice.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl extends ServiceImpl<DroneOrderMapper, DroneOrder> implements OrderService {
    
    @Autowired
    private DroneOrderMapper droneOrderMapper;
    
    @Autowired
    private DroneOrderItemMapper droneOrderItemMapper;
    
    @Autowired
    private PaymentServiceFeignClient paymentServiceFeignClient;
    
    @Autowired
    private CartServiceFeignClient cartServiceFeignClient;
    
    @Autowired
    private InventoryServiceFeignClient inventoryServiceFeignClient;

    @Override
    @Transactional
    public DroneOrder createOrder(Long userId, List<Long> cartIds, String shippingAddress, String consignee, String phone, String note) {
        // 从购物车获取商品信息
        List<CartItemDTO> cartItems = cartServiceFeignClient.getCartItemsByUserId(userId);
        if (cartItems.isEmpty()) {
            throw new RuntimeException("购物车为空，无法创建订单");
        }
        
        // 过滤出选中的购物车项
        List<CartItemDTO> selectedCartItems = cartItems.stream()
            .filter(item -> cartIds.contains(item.getId()))
            .collect(Collectors.toList());
        
        if (selectedCartItems.isEmpty()) {
            throw new RuntimeException("未选择任何购物车商品，无法创建订单");
        }
        
        // 检查库存
        for (CartItemDTO cartItem : selectedCartItems) {
            if (!inventoryServiceFeignClient.checkInventory(cartItem.getSkuId(), cartItem.getQuantity())) {
                throw new RuntimeException("商品 " + cartItem.getProductName() + " 库存不足");
            }
        }
        
        // 计算订单总金额
        BigDecimal totalAmount = selectedCartItems.stream()
            .map(item -> item.getPrice().multiply(new BigDecimal(item.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // 创建订单
        DroneOrder order = new DroneOrder();
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setPaymentAmount(totalAmount); // 暂时实付金额等于总金额
        order.setShippingFee(BigDecimal.ZERO); // 暂时运费为0
        order.setDiscountAmount(BigDecimal.ZERO); // 暂时无折扣
        order.setShippingAddress(shippingAddress);
        order.setConsignee(consignee);
        order.setPhone(phone);
        order.setNote(note);
        order.setStatus(OrderStatusEnum.UNPAID.getStatus()); // 未支付状态
        order.setCreateTime(new Date());
        order.setUpdateTime(new Date());
        
        // 生成订单号
        String orderNo = "ORD" + System.currentTimeMillis() + userId;
        order.setOrderNo(orderNo);
        
        // 插入订单主表
        droneOrderMapper.insert(order);
        
        // 创建订单明细
        for (CartItemDTO cartItem : selectedCartItems) {
            // 锁定库存
            inventoryServiceFeignClient.deductInventory(cartItem.getSkuId(), cartItem.getQuantity());
            
            DroneOrderItem orderItem = new DroneOrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setOrderNo(orderNo);
            orderItem.setProductId(cartItem.getSkuId()); // 使用skuId作为productId
            orderItem.setProductName(cartItem.getProductName());
            orderItem.setProductImage(cartItem.getProductImage());
            orderItem.setProductType(0); // 设置默认值
            orderItem.setProductSpec(""); // 设置默认值
            orderItem.setPrice(cartItem.getPrice());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setTotalPrice(cartItem.getPrice().multiply(new BigDecimal(cartItem.getQuantity())));
            orderItem.setCreateTime(new Date());
            orderItem.setUpdateTime(new Date());
            
            droneOrderItemMapper.insert(orderItem);
        }
        
        return droneOrderMapper.selectById(order.getId());
    }

    public DroneOrder updateOrderStatus(Long orderId, Integer status) {
        DroneOrder order = droneOrderMapper.selectById(orderId);
        if (order != null) {
            order.setStatus(status);
            order.setUpdateTime(new Date());
            droneOrderMapper.updateById(order);
            return order;
        }
        return null;
    }

    public DroneOrder getOrderByOrderNo(String orderNo) {
        QueryWrapper<DroneOrder> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_no", orderNo);
        List<DroneOrder> orders = droneOrderMapper.selectList(queryWrapper);
        return orders.isEmpty() ? null : orders.get(0);
    }

    public List<DroneOrder> getOrdersByUserId(Long userId) {
        QueryWrapper<DroneOrder> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        return droneOrderMapper.selectList(queryWrapper);
    }

    public DroneOrder getOrderByOrderId(Long orderId) {
        return droneOrderMapper.selectById(orderId);
    }

    @Override
    public IPage<OrderVO> getOrderList(Long userId, Integer page, Integer size) {
        Page<DroneOrder> pageParam = new Page<>(page, size);
        QueryWrapper<DroneOrder> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        IPage<DroneOrder> orderPage = droneOrderMapper.selectPage(pageParam, queryWrapper);
        
        // 将DroneOrder转换为OrderVO
        IPage<OrderVO> voPage = new Page<>();
        voPage.setCurrent(orderPage.getCurrent());
        voPage.setSize(orderPage.getSize());
        voPage.setTotal(orderPage.getTotal());
        voPage.setPages(orderPage.getPages());
        
        List<OrderVO> voList = orderPage.getRecords().stream().map(this::convertToOrderVO).collect(Collectors.toList());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public IPage<DroneOrder> getUserOrders(Long userId, com.baomidou.mybatisplus.extension.plugins.pagination.Page<DroneOrder> page) {
        QueryWrapper<DroneOrder> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        return droneOrderMapper.selectPage(page, queryWrapper);
    }

    @Override
    public DroneOrder getOrderDetail(Long orderId) {
        return droneOrderMapper.selectById(orderId);
    }

    @Override
    public boolean cancelOrder(Long orderId, Long userId) {
        DroneOrder order = droneOrderMapper.selectById(orderId);
        if (order != null && order.getUserId().equals(userId)) {
            // 检查订单是否可以取消（只有未支付的订单才能取消）
            if (order.getStatus().equals(OrderStatusEnum.UNPAID.getStatus())) {
                order.setStatus(OrderStatusEnum.CANCELLED.getStatus());
                order.setUpdateTime(new Date());
                return droneOrderMapper.updateById(order) > 0;
            }
        }
        return false;
    }

    @Override
    public boolean deleteOrder(Long orderId, Long userId) {
        DroneOrder order = droneOrderMapper.selectById(orderId);
        if (order != null && order.getUserId().equals(userId)) {
            return droneOrderMapper.deleteById(orderId) > 0;
        }
        return false;
    }

    @Override
    public IPage<OrderVO> getOrdersByStatus(Long userId, Integer status, Integer page, Integer size) {
        Page<DroneOrder> pageParam = new Page<>(page, size);
        QueryWrapper<DroneOrder> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("status", status);
        IPage<DroneOrder> orderPage = droneOrderMapper.selectPage(pageParam, queryWrapper);
        
        // 将DroneOrder转换为OrderVO
        IPage<OrderVO> voPage = new Page<>();
        voPage.setCurrent(orderPage.getCurrent());
        voPage.setSize(orderPage.getSize());
        voPage.setTotal(orderPage.getTotal());
        voPage.setPages(orderPage.getPages());
        
        List<OrderVO> voList = orderPage.getRecords().stream().map(this::convertToOrderVO).collect(Collectors.toList());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public IPage<DroneOrder> getOrdersByStatus(Long userId, Integer status, com.baomidou.mybatisplus.extension.plugins.pagination.Page<DroneOrder> page) {
        QueryWrapper<DroneOrder> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("status", status);
        return droneOrderMapper.selectPage(page, queryWrapper);
    }

    @Override
    public boolean confirmReceipt(Long orderId, Long userId) {
        DroneOrder order = droneOrderMapper.selectById(orderId);
        if (order != null && order.getUserId().equals(userId) && 
            order.getStatus().equals(OrderStatusEnum.SHIPPED.getStatus())) {
            order.setStatus(OrderStatusEnum.COMPLETED.getStatus());
            order.setCompleteTime(new Date());
            order.setUpdateTime(new Date());
            return droneOrderMapper.updateById(order) > 0;
        }
        return false;
    }

    @Override
    public List<OrderVO> getRecentOrders(Long userId, int size) {
        QueryWrapper<DroneOrder> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByDesc("create_time");
        queryWrapper.last("LIMIT " + size);
        List<DroneOrder> orders = droneOrderMapper.selectList(queryWrapper);
        
        return orders.stream().map(this::convertToOrderVO).collect(Collectors.toList());
    }

    @Override
    public List<DroneOrder> getRecentOrders(Long userId, Integer size) {
        QueryWrapper<DroneOrder> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByDesc("create_time");
        queryWrapper.last("LIMIT " + size);
        return droneOrderMapper.selectList(queryWrapper);
    }

    @Override
    public com.yukong.dronecommon.dto.UserDTO getUserInfo(Long userId) {
        // 暂时返回null，实际实现需要调用用户服务
        return null;
    }

    @Override
    public boolean processPayment(Long orderId, Integer paymentType) {
        DroneOrder order = droneOrderMapper.selectById(orderId);
        if (order != null) {
            order.setPaymentType(paymentType);
            order.setUpdateTime(new Date());
            return droneOrderMapper.updateById(order) > 0;
        }
        return false;
    }

    @Override
    public boolean processShipping(Long orderId, String shippingCompany, String trackingNumber) {
        DroneOrder order = droneOrderMapper.selectById(orderId);
        if (order != null && order.getStatus().equals(OrderStatusEnum.PAID.getStatus())) {
            order.setStatus(OrderStatusEnum.SHIPPED.getStatus());
            order.setShippingTime(new Date());
            order.setUpdateTime(new Date());
            return droneOrderMapper.updateById(order) > 0;
        }
        return false;
    }

    @Override
    public DroneOrder updateOrderStatusByPaymentId(Long paymentId, Integer status) {
        try {
            // 通过支付ID获取支付信息，从而获取订单ID
            ApiResponse<Object> paymentResponse = paymentServiceFeignClient.getPaymentById(paymentId);
            
            Long orderId = null;
            if (paymentResponse != null && paymentResponse.getCode() == 200) {
                Object paymentData = paymentResponse.getData();
                if (paymentData instanceof Map) {
                    Map<String, Object> paymentMap = (Map<String, Object>) paymentData;
                    Object orderIdObj = paymentMap.get("orderId");
                    if (orderIdObj instanceof Number) {
                        orderId = ((Number) orderIdObj).longValue();
                    } else if (orderIdObj instanceof String) {
                        orderId = Long.parseLong((String) orderIdObj);
                    }
                }
            }
            
            if (orderId == null) {
                // 如果无法从支付服务获取订单ID，返回失败
                System.out.println("无法从支付服务获取订单ID，支付ID: " + paymentId);
                return null;
            }
            
            // 根据支付状态更新订单状态
            Integer orderStatus = convertPaymentStatusToOrderStatus(status);
            
            // 更新订单状态
            DroneOrder order = droneOrderMapper.selectById(orderId);
            if (order != null) {
                order.setStatus(orderStatus);
                order.setUpdateTime(new Date());
                // 如果支付成功，记录支付时间
                if (status == 1) { // 支付成功
                    order.setPaymentTime(new Date());
                }
                int result = droneOrderMapper.updateById(order);
                if (result > 0) {
                    System.out.println("订单状态更新成功，订单ID: " + orderId + "，新状态: " + orderStatus);
                    return order;
                } else {
                    System.out.println("订单状态更新失败，订单ID: " + orderId);
                }
            } else {
                System.out.println("未找到对应订单，订单ID: " + orderId);
            }
        } catch (Exception e) {
            System.err.println("更新订单状态失败，支付ID: " + paymentId + "，错误: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * 将订单实体转换为VO
     */
    private OrderVO convertToOrderVO(DroneOrder order) {
        OrderVO vo = new OrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setUserId(order.getUserId());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setPaymentAmount(order.getPaymentAmount());
        vo.setDiscountAmount(order.getDiscountAmount());
        vo.setShippingFee(order.getShippingFee());
        vo.setPaymentType(order.getPaymentType());
        vo.setStatus(order.getStatus());
        vo.setShippingAddress(order.getShippingAddress());
        vo.setConsignee(order.getConsignee());
        vo.setPhone(order.getPhone());
        vo.setNote(order.getNote());
        vo.setPaymentTime(order.getPaymentTime());
        vo.setShippingTime(order.getShippingTime());
        vo.setCompleteTime(order.getCompleteTime());
        vo.setCreateTime(order.getCreateTime());
        vo.setUpdateTime(order.getUpdateTime());
        return vo;
    }
    
    /**
     * 将支付状态转换为订单状态
     */
    private Integer convertPaymentStatusToOrderStatus(Integer paymentStatus) {
        switch (paymentStatus) {
            case 1: // 支付成功
                return OrderStatusEnum.PAID.getStatus();
            case 2: // 支付失败
                return OrderStatusEnum.UNPAID.getStatus();
            case 3: // 已取消
                return OrderStatusEnum.CANCELLED.getStatus();
            default:
                return OrderStatusEnum.UNPAID.getStatus();
        }
    }
    
    // 新增：处理支付成功的订单
    @Override
    @Transactional
    public boolean handlePaymentSuccess(Long orderId, String transactionId) {
        DroneOrder order = droneOrderMapper.selectById(orderId);
        if (order != null && order.getStatus().equals(OrderStatusEnum.UNPAID.getStatus())) {
            order.setStatus(OrderStatusEnum.PAID.getStatus());
            order.setPaymentTime(new Date());
            order.setUpdateTime(new Date());
            return droneOrderMapper.updateById(order) > 0;
        }
        return false;
    }

    // 新增：获取订单统计信息
    @Override
    public Object getOrderStatistics(Long userId) {
        Map<String, Object> statistics = new HashMap<>();
        
        // 总订单数
        QueryWrapper<DroneOrder> allQuery = new QueryWrapper<>();
        allQuery.eq("user_id", userId);
        statistics.put("totalOrders", droneOrderMapper.selectCount(allQuery));
        
        // 各状态订单数
        for (OrderStatusEnum status : OrderStatusEnum.values()) {
            QueryWrapper<DroneOrder> statusQuery = new QueryWrapper<>();
            statusQuery.eq("user_id", userId);
            statusQuery.eq("status", status.getStatus());
            statistics.put(status.name().toLowerCase() + "Orders", droneOrderMapper.selectCount(statusQuery));
        }
        
        // 总消费金额
        QueryWrapper<DroneOrder> paidQuery = new QueryWrapper<>();
        paidQuery.eq("user_id", userId);
        paidQuery.eq("status", OrderStatusEnum.PAID.getStatus());
        paidQuery.or(wrapper -> wrapper.eq("status", OrderStatusEnum.SHIPPED.getStatus()));
        paidQuery.or(wrapper -> wrapper.eq("status", OrderStatusEnum.COMPLETED.getStatus()));
        List<DroneOrder> paidOrders = droneOrderMapper.selectList(paidQuery);
        BigDecimal totalSpent = paidOrders.stream()
            .map(DroneOrder::getPaymentAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        statistics.put("totalSpent", totalSpent);
        
        return statistics;
    }

    // 新增：更新订单物流信息
    @Override
    public boolean updateLogisticsInfo(Long orderId, String shippingCompany, String trackingNumber) {
        DroneOrder order = droneOrderMapper.selectById(orderId);
        if (order != null) {
            order.setStatus(OrderStatusEnum.SHIPPED.getStatus());
            order.setShippingTime(new Date());
            order.setUpdateTime(new Date());
            return droneOrderMapper.updateById(order) > 0;
        }
        return false;
    }

    // 新增：获取订单列表（带搜索条件）
    @Override
    public IPage<DroneOrder> getOrdersWithConditions(Long userId, Integer status, String orderNo, Page<DroneOrder> page) {
        QueryWrapper<DroneOrder> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        if (orderNo != null && !orderNo.trim().isEmpty()) {
            queryWrapper.like("order_no", orderNo);
        }
        return droneOrderMapper.selectPage(page, queryWrapper);
    }

    @Override
    public DroneOrder getById(Long orderId) {
        return droneOrderMapper.selectById(orderId);
    }
    
    @Override
    @Transactional
    public boolean applyRefund(Long orderId, Long userId, String reason) {
        DroneOrder order = droneOrderMapper.selectById(orderId);
        if (order != null && order.getUserId().equals(userId)) {
            // 只有已支付或已发货的订单才能申请退款
            if (order.getStatus().equals(OrderStatusEnum.PAID.getStatus()) || 
                order.getStatus().equals(OrderStatusEnum.SHIPPED.getStatus())) {
                order.setStatus(OrderStatusEnum.REFUNDED.getStatus()); // 直接设置为已退款状态
                order.setUpdateTime(new Date());
                return droneOrderMapper.updateById(order) > 0;
            }
        }
        return false;
    }
    
    @Override
    @Transactional
    public boolean processRefund(Long orderId, Integer refundStatus) {
        DroneOrder order = droneOrderMapper.selectById(orderId);
        if (order != null) {
            order.setStatus(refundStatus);
            order.setUpdateTime(new Date());
            return droneOrderMapper.updateById(order) > 0;
        }
        return false;
    }
    
    @Override
    @Transactional
    public boolean closeOrder(Long orderId, Long userId) {
        DroneOrder order = droneOrderMapper.selectById(orderId);
        if (order != null && order.getUserId().equals(userId)) {
            // 只有未支付或已取消的订单才能关闭
            if (order.getStatus().equals(OrderStatusEnum.UNPAID.getStatus()) || 
                order.getStatus().equals(OrderStatusEnum.CANCELLED.getStatus())) {
                // 这里可以添加订单关闭的逻辑，比如释放库存等
                return droneOrderMapper.updateById(order) > 0;
            }
        }
        return false;
    }
}