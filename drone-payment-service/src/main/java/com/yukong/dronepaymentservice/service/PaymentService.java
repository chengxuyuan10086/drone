package com.yukong.dronepaymentservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yukong.dronecommon.vo.PayStatusVO;
import com.yukong.dronecommon.vo.PayVO;
import com.yukong.dronepaymentservice.pojo.entity.DronePayment;

public interface PaymentService extends IService<DronePayment> {
    
    /**
     * 创建支付记录
     * @param payment 支付信息
     * @return 支付记录
     */
    DronePayment createPayment(DronePayment payment);
    
    /**
     * 创建支付记录
     * @param orderId 订单ID
     * @param orderNo 订单编号
     * @param userId 用户ID
     * @param amount 支付金额
     * @param paymentType 支付方式
     * @return 支付记录ID
     */
    Long createPayment(Long orderId, String orderNo, Long userId, Double amount, Integer paymentType);
    
    /**
     * 更新支付状态
     * @param paymentId 支付记录ID
     * @param status 支付状态
     * @return 是否更新成功
     */
    boolean updatePaymentStatus(Long paymentId, Integer status);
    
    /**
     * 更新支付状态
     * @param paymentId 支付记录ID
     * @param status 支付状态
     * @param transactionId 第三方交易号
     * @return 是否更新成功
     */
    boolean updatePaymentStatus(Long paymentId, Integer status, String transactionId);
    
    /**
     * 根据订单ID获取支付记录
     * @param orderId 订单ID
     * @return 支付记录
     */
    DronePayment getPaymentByOrderId(Long orderId);
    
    /**
     * 根据订单ID获取支付记录（别名方法）
     * @param orderId 订单ID
     * @return 支付记录
     */
    DronePayment getPaymentByOrder(Long orderId);
    
    /**
     * 处理支付回调
     * @param paymentId 支付记录ID
     * @param status 支付状态
     * @param transactionId 第三方交易号
     * @param callbackContent 回调内容
     * @return 是否处理成功
     */
    boolean handlePaymentCallback(Long paymentId, Integer status, String transactionId, String callbackContent);
    
    /**
     * 取消支付
     * @param paymentId 支付ID
     * @return 是否取消成功
     */
    boolean cancelPayment(Long paymentId);
    
    /**
     * 申请退款
     * @param paymentId 支付ID
     * @return 是否申请成功
     */
    boolean requestRefund(Long paymentId);
    
    /**
     * 创建支付订单
     * @param orderNo 订单号
     * @param amount 金额
     * @param payType 支付类型
     * @return 支付参数
     */
    PayVO createPayOrder(String orderNo, java.math.BigDecimal amount, Integer payType);
    
    /**
     * 查询支付状态
     * @param orderNo 订单号
     * @param payType 支付类型
     * @return 支付状态
     */
    PayStatusVO queryPayStatus(String orderNo, Integer payType);
}