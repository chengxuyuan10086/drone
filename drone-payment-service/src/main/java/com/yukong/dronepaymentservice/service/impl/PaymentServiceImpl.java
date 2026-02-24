package com.yukong.dronepaymentservice.service.impl;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yukong.dronecommon.constant.PayTypeEnum;
import com.yukong.dronecommon.vo.PayStatusVO;
import com.yukong.dronecommon.vo.PayVO;
import com.yukong.dronepaymentservice.feign.OrderServiceFeignClient;
import com.yukong.dronepaymentservice.mapper.DronePaymentMapper;
import com.yukong.dronepaymentservice.pojo.entity.DronePayment;
import com.yukong.dronepaymentservice.service.PaymentService;
import com.yukong.dronepaymentservice.util.AlipayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentServiceImpl extends ServiceImpl<DronePaymentMapper, DronePayment> implements PaymentService {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentServiceImpl.class);
    
    @Autowired
    private DronePaymentMapper dronePaymentMapper;
    
    @Autowired
    private OrderServiceFeignClient orderServiceFeignClient;
    
    // 支付宝沙箱配置
    @Value("${alipay.app-id:2021004123456789}")
    private String alipayAppId;
    
    @Value("${alipay.private-key:MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQC}")
    private String alipayPrivateKey;
    
    @Value("${alipay.public-key:MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA}")
    private String alipayPublicKey;
    
    @Value("${alipay.gateway-url:https://openapi-sandbox.dl.alipaydev.com/gateway.do}")
    private String alipayGatewayUrl;
    
    @Value("${alipay.format:json}")
    private String alipayFormat;
    
    @Value("${alipay.charset:UTF-8}")
    private String alipayCharset;
    
    @Value("${alipay.sign-type:RSA2}")
    private String alipaySignType;
    
    // 微信支付配置
    @Value("${wechat.app-id:wxd123456789abcdef}")
    private String wechatAppId;
    
    @Value("${wechat.mch-id:1234567890}")
    private String wechatMchId;
    
    @Value("${wechat.api-key:12345678901234567890123456789012}")
    private String wechatApiKey;
    
    @Override
    @Transactional
    public Long createPayment(Long orderId, String orderNo, Long userId, Double amount, Integer paymentType) {
        // 检查是否已存在相同订单的支付记录
        QueryWrapper<DronePayment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", orderId);
        List<DronePayment> existingPayments = dronePaymentMapper.selectList(queryWrapper);
        
        // 如果已存在支付记录，返回最新的支付记录ID
        if (!existingPayments.isEmpty()) {
            // 返回最新的支付记录ID
            DronePayment latestPayment = existingPayments.get(existingPayments.size() - 1);
            return latestPayment.getId();
        }
        
        // 创建新的支付记录
        DronePayment payment = new DronePayment();
        payment.setOrderId(orderId);
        payment.setOrderNo(orderNo);
        payment.setUserId(userId);
        payment.setPaymentAmount(BigDecimal.valueOf(amount));
        payment.setPaymentType(paymentType);
        payment.setPaymentStatus(0); // 未支付
        payment.setCreateTime(new Date());
        payment.setUpdateTime(new Date());
        dronePaymentMapper.insert(payment);
        return payment.getId();
    }
    
    @Override
    @Transactional
    public boolean updatePaymentStatus(Long paymentId, Integer status, String transactionId) {
        DronePayment payment = dronePaymentMapper.selectById(paymentId);
        if (payment != null) {
            payment.setPaymentStatus(status);
            if (transactionId != null) {
                payment.setTransactionId(transactionId);
            }
            payment.setPaymentTime(new Date());
            payment.setUpdateTime(new Date());
            dronePaymentMapper.updateById(payment);
            
            // 如果支付成功，通知订单服务更新订单状态
            if (status == 1) { // 假设1表示支付成功
                notifyOrderService(payment.getOrderId(), 1); // 通知订单服务更新为已支付状态
            }
            
            return true;
        }
        return false;
    }
    
    @Override
    public DronePayment getPaymentByOrderId(Long orderId) {
        QueryWrapper<DronePayment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", orderId);
        queryWrapper.orderByDesc("create_time");
        List<DronePayment> payments = dronePaymentMapper.selectList(queryWrapper);
        return payments.isEmpty() ? null : payments.get(0);
    }
    
    @Override
    @Transactional
    public boolean handlePaymentCallback(Long paymentId, Integer status, String transactionId, String callbackContent) {
        DronePayment payment = dronePaymentMapper.selectById(paymentId);
        if (payment != null) {
            payment.setPaymentStatus(status);
            if (transactionId != null) {
                payment.setTransactionId(transactionId);
            }
            payment.setCallbackContent(callbackContent);
            payment.setCallbackTime(new Date());
            payment.setUpdateTime(new Date());
            dronePaymentMapper.updateById(payment);
            
            // 如果支付成功，通知订单服务更新订单状态
            if (status == 1) { // 假设1表示支付成功
                notifyOrderService(payment.getOrderId(), 1); // 通知订单服务更新为已支付状态
            }
            
            return true;
        }
        return false;
    }
    
    /**
     * 通知订单服务更新订单状态
     * @param orderId 订单ID
     * @param status 订单状态
     */
    private void notifyOrderService(Long orderId, Integer status) {
        try {
            // 调用订单服务的handlePaymentSuccess接口更新订单状态
            orderServiceFeignClient.handlePaymentSuccess(orderId, "");
        } catch (Exception e) {
            // 记录日志，后续可以添加重试机制
            System.err.println("通知订单服务失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 取消支付
     * @param paymentId 支付ID
     * @return 是否取消成功
     */
    @Override
    @Transactional
    public boolean cancelPayment(Long paymentId) {
        DronePayment payment = dronePaymentMapper.selectById(paymentId);
        if (payment != null && payment.getPaymentStatus() == 0) { // 只有未支付的才能取消
            payment.setPaymentStatus(3); // 3表示已取消
            payment.setUpdateTime(new Date());
            dronePaymentMapper.updateById(payment);
            return true;
        }
        return false;
    }
    
    /**
     * 申请退款
     * @param paymentId 支付ID
     * @return 是否申请成功
     */
    @Override
    @Transactional
    public boolean requestRefund(Long paymentId) {
        DronePayment payment = dronePaymentMapper.selectById(paymentId);
        if (payment != null && payment.getPaymentStatus() == 1) { // 只有已支付的才能退款
            payment.setPaymentStatus(4); // 4表示退款申请中
            payment.setUpdateTime(new Date());
            dronePaymentMapper.updateById(payment);
            return true;
        }
        return false;
    }
    
    @Override
    @Transactional
    public DronePayment createPayment(DronePayment payment) {
        payment.setCreateTime(new Date());
        payment.setUpdateTime(new Date());
        // 如果状态未设置，默认为未支付
        if (payment.getPaymentStatus() == null) {
            payment.setPaymentStatus(0);
        }
        int result = dronePaymentMapper.insert(payment);
        if (result > 0) {
            return dronePaymentMapper.selectById(payment.getId());
        }
        return null;
    }
    
    @Override
    @Transactional
    public boolean updatePaymentStatus(Long paymentId, Integer status) {
        DronePayment payment = dronePaymentMapper.selectById(paymentId);
        if (payment != null) {
            payment.setPaymentStatus(status);
            payment.setUpdateTime(new Date());
            dronePaymentMapper.updateById(payment);
            return true;
        }
        return false;
    }
    
    @Override
    public DronePayment getPaymentByOrder(Long orderId) {
        return getPaymentByOrderId(orderId);
    }
    
    @Override
    public PayVO createPayOrder(String orderNo, BigDecimal amount, Integer payType) {
        PayTypeEnum payTypeEnum = PayTypeEnum.getByCode(payType);
        if (payTypeEnum == null) {
            throw new IllegalArgumentException("不支持的支付类型: " + payType);
        }
        
        // 生成支付参数
        PayVO payVO = new PayVO();
        payVO.setOrderNo(orderNo);
        payVO.setAmount(amount);
        payVO.setPayType(payType);
        payVO.setNeedRedirect(true);
        
        switch (payTypeEnum) {
            case ALIPAY:
                try {
                    // 创建支付宝客户端
                    AlipayClient alipayClient = AlipayUtils.createAlipayClient(
                            alipayGatewayUrl,
                            alipayAppId,
                            alipayPrivateKey,
                            alipayFormat,
                            alipayCharset,
                            alipayPublicKey,
                            alipaySignType
                    );
                    
                    // 生成同步回调地址（需要根据实际部署情况修改）
                    String returnUrl = "http://localhost:8080/payment/result";
                    // 生成异步回调地址（需要根据实际部署情况修改）
                    String notifyUrl = "http://localhost:8080/api/payments/alipay/callback";
                    
                    // 生成支付宝支付表单
                    String payForm = AlipayUtils.generatePcPayParams(
                            alipayClient,
                            orderNo,
                            amount.toString(),
                            "无人机商城订单",
                            returnUrl,
                            notifyUrl
                    );
                    
                    payVO.setPayParams(payForm);
                    payVO.setRedirectUrl(alipayGatewayUrl);
                    logger.info("生成支付宝支付参数成功，订单号: {}", orderNo);
                } catch (AlipayApiException e) {
                    logger.error("生成支付宝支付参数失败: {}", e.getMessage());
                    // 生成失败时使用模拟参数，确保流程不中断
                    String alipayQRCode = generateAlipayQRCode(orderNo, amount);
                    payVO.setQrCodeUrl(alipayQRCode);
                    payVO.setPayParams(alipayQRCode);
                    payVO.setRedirectUrl(alipayGatewayUrl);
                }
                break;
            case WECHAT_PAY:
                // 生成微信支付参数
                String wechatQRCode = generateWechatQRCode(orderNo, amount);
                payVO.setQrCodeUrl(wechatQRCode);
                payVO.setPayParams(wechatQRCode);
                payVO.setRedirectUrl("https://api.mch.weixin.qq.com/pay/unifiedorder");
                break;
            case UNION_PAY:
                // 生成银联支付参数
                String unionPayQRCode = generateUnionPayQRCode(orderNo, amount);
                payVO.setQrCodeUrl(unionPayQRCode);
                payVO.setPayParams(unionPayQRCode);
                payVO.setRedirectUrl("https://gateway.95516.com/");
                break;
            default:
                throw new IllegalArgumentException("不支持的支付类型: " + payType);
        }
        
        // 生成唯一的支付ID
        payVO.setPaymentId(System.currentTimeMillis());
        
        return payVO;
    }
    
    @Override
    public PayStatusVO queryPayStatus(String orderNo, Integer payType) {
        // 根据订单号和支付类型查询支付状态
        QueryWrapper<DronePayment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_no", orderNo);
        queryWrapper.eq("payment_type", payType);
        queryWrapper.orderByDesc("create_time");
        
        List<DronePayment> payments = dronePaymentMapper.selectList(queryWrapper);
        
        if (payments.isEmpty()) {
            PayStatusVO statusVO = new PayStatusVO();
            statusVO.setOrderNo(orderNo);
            statusVO.setStatus(0); // 未支付
            statusVO.setStatusDesc("未找到支付记录");
            return statusVO;
        }
        
        DronePayment latestPayment = payments.get(0);
        PayStatusVO statusVO = new PayStatusVO();
        statusVO.setPaymentId(latestPayment.getId());
        statusVO.setOrderNo(orderNo);
        statusVO.setStatus(latestPayment.getPaymentStatus());
        statusVO.setTransactionId(latestPayment.getTransactionId());
        
        // 设置状态描述
        switch (latestPayment.getPaymentStatus()) {
            case 0:
                statusVO.setStatusDesc("未支付");
                break;
            case 1:
                statusVO.setStatusDesc("支付成功");
                break;
            case 2:
                statusVO.setStatusDesc("支付失败");
                break;
            case 3:
                statusVO.setStatusDesc("已取消");
                break;
            case 4:
                statusVO.setStatusDesc("退款中");
                break;
            default:
                statusVO.setStatusDesc("未知状态");
        }
        
        // 设置支付时间
        if (latestPayment.getPaymentTime() != null) {
            statusVO.setPayTime(latestPayment.getPaymentTime().toString());
        }
        
        return statusVO;
    }
    
    /**
     * 生成支付宝沙箱二维码
     * @param orderNo 订单号
     * @param amount 金额
     * @return 二维码内容
     */
    private String generateAlipayQRCode(String orderNo, BigDecimal amount) {
        // 在实际应用中，这里会调用支付宝SDK生成真正的支付二维码
        // 这里返回模拟的二维码内容
        return "https://openapi.alipaydev.com/gateway.do?" +
               "out_trade_no=" + orderNo + 
               "&total_amount=" + amount + 
               "&subject=无人机商城订单";
    }
    
    /**
     * 生成微信支付二维码
     * @param orderNo 订单号
     * @param amount 金额
     * @return 二维码内容
     */
    private String generateWechatQRCode(String orderNo, BigDecimal amount) {
        // 在实际应用中，这里会调用微信支付API生成预支付交易会话标识
        // 这里返回模拟的二维码内容
        return "weixin://wxpay/bizpayurl?pr=" + UUID.randomUUID().toString().substring(0, 16);
    }
    
    /**
     * 生成银联支付二维码
     * @param orderNo 订单号
     * @param amount 金额
     * @return 二维码内容
     */
    private String generateUnionPayQRCode(String orderNo, BigDecimal amount) {
        // 在实际应用中，这里会调用银联支付API
        // 这里返回模拟的二维码内容
        return "https://gateway.95516.com/?tn=" + orderNo;
    }
}