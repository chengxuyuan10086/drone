package com.yukong.dronepaymentservice.handler;

import com.yukong.dronepaymentservice.pojo.entity.DronePayment;
import com.yukong.dronepaymentservice.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 支付回调处理器
 */
@Component
public class PaymentCallbackHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentCallbackHandler.class);
    
    @Autowired
    private PaymentService paymentService;
    
    /**
     * 处理支付回调数据
     * 
     * @param callbackData 回调数据
     */
    public void handlePaymentCallback(Map<String, Object> callbackData) {
        try {
            logger.info("处理支付回调数据: {}", callbackData);
            
            // 解析回调数据
            Long paymentId = (Long) callbackData.get("paymentId");
            Integer status = (Integer) callbackData.get("status");
            String transactionId = (String) callbackData.get("transactionId");
            String callbackContent = (String) callbackData.get("callbackContent");
            
            // 验证必要参数
            if (paymentId == null || status == null) {
                logger.error("支付回调数据参数不完整: {}", callbackData);
                return;
            }
            
            // 更新支付记录
            boolean result = paymentService.handlePaymentCallback(paymentId, status, transactionId, callbackContent);
            
            if (result) {
                logger.info("支付回调处理成功，支付ID: {}，状态: {}", paymentId, status);
                
                // 这里可以发送通知给订单服务更新订单状态
                // sendNotificationToOrderService(paymentId, status);
            } else {
                logger.error("支付回调处理失败，支付ID: {}", paymentId);
            }
        } catch (Exception e) {
            logger.error("处理支付回调数据异常", e);
        }
    }
    
    /**
     * 发送通知给订单服务
     * 
     * @param paymentId 支付ID
     * @param status 支付状态
     */
    private void sendNotificationToOrderService(Long paymentId, Integer status) {
        // 这里可以使用Feign客户端通知订单服务
        // 示例代码如下：
        /*
        try {
            // 通过Feign客户端调用订单服务
            orderService.updateOrderStatusByPaymentId(paymentId, status);
            logger.info("通知订单服务更新状态成功，支付ID: {}，状态: {}", paymentId, status);
        } catch (Exception e) {
            logger.error("通知订单服务失败", e);
            // 可以考虑重试机制
        }
        */
    }
}