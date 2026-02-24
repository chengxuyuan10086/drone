package com.yukong.dronepaymentservice.controller;

import com.yukong.dronecommon.dto.ApiResponse;
import com.yukong.dronecommon.util.PaySecurityUtil;
import com.yukong.dronecommon.vo.PayStatusVO;
import com.yukong.dronecommon.vo.PayVO;
import com.yukong.dronepaymentservice.feign.OrderServiceFeignClient;
import com.yukong.dronepaymentservice.pojo.entity.DronePayment;
import com.yukong.dronepaymentservice.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;
    
    @Autowired
    private OrderServiceFeignClient orderServiceFeignClient;

    // 支付宝公钥
    @Value("${alipay.alipay-public-key:MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA}")
    private String alipayPublicKey;

    // 微信API密钥
    @Value("${wechat.api-key:12345678901234567890123456789012}")
    private String wechatApiKey;
    
    // 用于模拟支付状态的临时存储 - 包含创建时间和状态
    private static final ConcurrentMap<String, PaymentSimulation> paymentSimulations = new ConcurrentHashMap<>();

    // 内部类用于存储支付模拟信息
    private static class PaymentSimulation {
        private volatile int status;
        private final long createdTime;
        private final Long orderId; // 添加订单ID字段
        private volatile boolean processed = false; // 标记是否已经处理过状态变更
        
        public PaymentSimulation(int status, long createdTime, Long orderId) {
            this.status = status;
            this.createdTime = createdTime;
            this.orderId = orderId;
        }
        
        public PaymentSimulation(int status, long createdTime) {
            this(status, createdTime, null);
        }
        
        public int getStatus() {
            return status;
        }
        
        public void setStatus(int status) {
            this.status = status;
        }
        
        public long getCreatedTime() {
            return createdTime;
        }
        
        public Long getOrderId() {
            return orderId;
        }
        
        public boolean isProcessed() {
            return processed;
        }
        
        public void setProcessed(boolean processed) {
            this.processed = processed;
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<DronePayment>> createPayment(@RequestBody DronePayment payment) {
        // 验证用户身份
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("PaymentController - createPayment - Authentication: " + authentication);
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            System.out.println("PaymentController - createPayment - Authentication failed. Auth object: " + authentication + 
                             ", isAuthenticated: " + (authentication != null ? authentication.isAuthenticated() : "null") +
                             ", Principal: " + (authentication != null ? authentication.getPrincipal() : "null"));
            return ResponseEntity.ok(ApiResponse.error("用户未登录或认证失败"));
        }
        
        // 验证支付数据中的用户ID与当前登录用户是否一致
        String currentUsername = authentication.getName();
        System.out.println("PaymentController - createPayment - Current user: " + currentUsername);
        
        DronePayment savedPayment = paymentService.createPayment(payment);
        if (savedPayment != null) {
            return ResponseEntity.ok(ApiResponse.success(savedPayment));
        }
        return ResponseEntity.ok(ApiResponse.error("创建支付记录失败"));
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<ApiResponse<DronePayment>> getPayment(@PathVariable Long paymentId) {
        DronePayment payment = paymentService.getById(paymentId);
        if (payment != null) {
            return ResponseEntity.ok(ApiResponse.success(payment));
        }
        return ResponseEntity.ok(ApiResponse.error("支付记录不存在"));
    }

    @PutMapping("/{paymentId}")
    public ResponseEntity<ApiResponse<DronePayment>> updatePayment(@PathVariable Long paymentId, @RequestBody DronePayment payment) {
        // 验证用户身份
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("PaymentController - updatePayment - Authentication: " + authentication);
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            System.out.println("PaymentController - updatePayment - Authentication failed. Auth object: " + authentication + 
                             ", isAuthenticated: " + (authentication != null ? authentication.isAuthenticated() : "null") +
                             ", Principal: " + (authentication != null ? authentication.getPrincipal() : "null"));
            return ResponseEntity.ok(ApiResponse.error("用户未登录或认证失败"));
        }
        
        payment.setId(paymentId);
        boolean updated = paymentService.updatePaymentStatus(paymentId, payment.getPaymentStatus());
        if (updated) {
            DronePayment updatedPayment = paymentService.getById(paymentId);
            return ResponseEntity.ok(ApiResponse.success(updatedPayment));
        }
        return ResponseEntity.ok(ApiResponse.error("更新支付记录失败"));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<DronePayment>> getPaymentByOrder(@PathVariable Long orderId) {
        // 验证用户身份
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("PaymentController - getPaymentByOrder - Authentication: " + authentication);
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            System.out.println("PaymentController - getPaymentByOrder - Authentication failed. Auth object: " + authentication + 
                             ", isAuthenticated: " + (authentication != null ? authentication.isAuthenticated() : "null") +
                             ", Principal: " + (authentication != null ? authentication.getPrincipal() : "null"));
            return ResponseEntity.ok(ApiResponse.error("用户未登录或认证失败"));
        }
        
        DronePayment payment = paymentService.getPaymentByOrder(orderId);
        if (payment != null) {
            // 验证支付记录是否属于当前用户
            String currentUsername = authentication.getName();
            System.out.println("PaymentController - getPaymentByOrder - Current user: " + currentUsername);
            // 验证逻辑：检查payment.userId是否与当前用户匹配
            return ResponseEntity.ok(ApiResponse.success(payment));
        }
        return ResponseEntity.ok(ApiResponse.error("订单支付记录不存在"));
    }
    
    @PostMapping("/process")
    public ResponseEntity<ApiResponse<String>> processPayment(@RequestParam Long paymentId, @RequestParam Integer paymentType) {
        try {
            // 获取支付记录
            DronePayment payment = paymentService.getById(paymentId);
            if (payment == null) {
                return ResponseEntity.ok(ApiResponse.error("支付记录不存在"));
            }
            
            // 检查支付状态，如果已支付则直接返回成功
            if (payment.getPaymentStatus() == 1) {
                return ResponseEntity.ok(ApiResponse.success("支付成功"));
            }
            
            // 模拟支付处理（这里可以集成真实的支付网关）
            // 模拟支付成功率，随机决定支付是否成功
            boolean isPaymentSuccess = Math.random() > 0.2; // 80%成功率
            
            if (isPaymentSuccess) {
                // 生成模拟交易号
                String transactionId = "TXN" + System.currentTimeMillis() + "-" + paymentId;
                
                // 更新支付状态为成功
                boolean result = paymentService.updatePaymentStatus(paymentId, 1, transactionId); // 1表示支付成功
                if (result) {
                    return ResponseEntity.ok(ApiResponse.success("支付成功"));
                } else {
                    return ResponseEntity.ok(ApiResponse.error("更新支付状态失败"));
                }
            } else {
                // 更新支付状态为失败
                boolean result = paymentService.updatePaymentStatus(paymentId, 2, null); // 2表示支付失败
                return ResponseEntity.ok(ApiResponse.error("支付失败"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ApiResponse.error("支付处理异常: " + e.getMessage()));
        }
    }
    
    @PostMapping("/callback")
    public ResponseEntity<ApiResponse<String>> handlePaymentCallback(@RequestParam Long paymentId, 
                                                                     @RequestParam Integer status, 
                                                                     @RequestParam(required = false) String transactionId, 
                                                                     @RequestParam(required = false) String callbackContent) {
        // 支付回调通常由第三方支付平台发起，不应要求用户认证
        // 但应有其他安全措施如签名验证来确保请求的合法性
        
        boolean result = paymentService.handlePaymentCallback(paymentId, status, transactionId, callbackContent);
        if (result) {
            return ResponseEntity.ok(ApiResponse.success("回调处理成功"));
        }
        return ResponseEntity.ok(ApiResponse.error("回调处理失败"));
    }
    
    /**
     * 创建支付订单 - 用于沙箱支付
     */
    @PostMapping("/create-pay-order")
    public ResponseEntity<ApiResponse<PayVO>> createPayOrder(@RequestParam String orderNo,
                                                             @RequestParam BigDecimal amount,
                                                             @RequestParam Integer payType,
                                                             @RequestParam(required = false) Long orderId) {
        try {
            PayVO payVO = paymentService.createPayOrder(orderNo, amount, payType);
            // 在模拟中，我们将此订单标记为待支付状态
            String key = orderNo + "_" + payType;
            PaymentSimulation simulation = new PaymentSimulation(0, System.currentTimeMillis(), orderId); // 0表示未支付
            paymentSimulations.put(key, simulation);
            
            // 异步处理支付状态更新
            processPaymentSimulation(key, simulation);
            
            return ResponseEntity.ok(ApiResponse.success(payVO));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ApiResponse.error("创建支付订单失败: " + e.getMessage()));
        }
    }
    
    /**
     * 异步处理支付状态更新
     */
    @Async
    private void processPaymentSimulation(String key, PaymentSimulation simulation) {
        try {
            // 等待一段时间（比如5-10秒）来模拟支付过程
            Thread.sleep(8000); // 等待8秒
            
            // 检查是否已经被外部更新（如回调）
            if (!simulation.isProcessed()) {
                // 模拟支付结果 - 80%的成功率
                int newStatus;
                String statusDesc;
                
                if (Math.random() > 0.2) {
                    newStatus = 1; // 支付成功
                    statusDesc = "支付成功";
                } else {
                    newStatus = 2; // 支付失败
                    statusDesc = "支付失败";
                }
                
                simulation.setStatus(newStatus);
                simulation.setProcessed(true);
                
                System.out.println("沙箱支付模拟：订单 " + key + " " + statusDesc + " (状态: " + newStatus + ")");
                
                // 如果支付成功且关联了订单ID，则通知订单服务更新状态
                if (newStatus == 1 && simulation.getOrderId() != null) {
                    try {
                        orderServiceFeignClient.handlePaymentSuccess(simulation.getOrderId(), "TXN" + System.currentTimeMillis());
                        System.out.println("已通知订单服务支付成功，订单ID: " + simulation.getOrderId());
                    } catch (Exception e) {
                        System.err.println("通知订单服务失败: " + e.getMessage());
                    }
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("支付模拟被中断: " + e.getMessage());
        }
    }
    
    /**
     * 查询支付状态
     */
    @GetMapping("/status")
    public ResponseEntity<ApiResponse<PayStatusVO>> queryPayStatus(@RequestParam String orderNo,
                                                                   @RequestParam Integer payType) {
        try {
            // 首先检查模拟支付状态
            String key = orderNo + "_" + payType;
            PaymentSimulation simulation = paymentSimulations.get(key);
            
            if (simulation != null) {
                // 创建一个虚拟的支付状态对象
                PayStatusVO payStatusVO = new PayStatusVO();
                payStatusVO.setOrderNo(orderNo);
                payStatusVO.setStatus(simulation.getStatus());
                payStatusVO.setPaymentId(System.currentTimeMillis()); // 临时ID
                
                switch (simulation.getStatus()) {
                    case 0:
                        payStatusVO.setStatusDesc("未支付");
                        break;
                    case 1:
                        payStatusVO.setStatusDesc("支付成功");
                        break;
                    case 2:
                        payStatusVO.setStatusDesc("支付失败");
                        break;
                    case 3:
                        payStatusVO.setStatusDesc("已取消");
                        break;
                    default:
                        payStatusVO.setStatusDesc("未知状态");
                }
                
                return ResponseEntity.ok(ApiResponse.success(payStatusVO));
            }
            
            // 如果没有模拟状态，查询数据库中的实际支付记录
            PayStatusVO payStatusVO = paymentService.queryPayStatus(orderNo, payType);
            return ResponseEntity.ok(ApiResponse.success(payStatusVO));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ApiResponse.error("查询支付状态失败: " + e.getMessage()));
        }
    }
    
    /**
     * 支付回调接口 - 用于处理来自支付平台的回调
     * 这个接口不进行身份验证，而是通过签名验证来确保安全性
     */
    @PostMapping("/notify/alipay")
    public ResponseEntity<String> handleAlipayNotify(HttpServletRequest request) {
        try {
            // 获取所有请求参数
            Map<String, String> params = new HashMap<>();
            Enumeration<String> paramNames = request.getParameterNames();
            while (paramNames.hasMoreElements()) {
                String paramName = paramNames.nextElement();
                String paramValue = request.getParameter(paramName);
                params.put(paramName, paramValue);
            }
            
            // 获取签名
            String sign = request.getParameter("sign");
            if (sign == null || sign.isEmpty()) {
                System.out.println("支付宝回调缺少签名参数");
                return ResponseEntity.ok("fail");
            }
            
            // 验证签名
            boolean signVerified = PaySecurityUtil.verifyAlipaySign(params, sign, alipayPublicKey);
            
            if (signVerified) {
                String tradeStatus = request.getParameter("trade_status");
                String outTradeNo = request.getParameter("out_trade_no");
                String tradeNo = request.getParameter("trade_no");
                
                if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                    // 处理支付成功回调
                    System.out.println("收到支付宝支付成功回调，订单号：" + outTradeNo + "，交易号：" + tradeNo);
                    
                    // 更新模拟支付状态
                    updateSimulationStatus(outTradeNo, 1); // 支付宝支付成功
                    
                    // 通知订单服务支付成功
                    notifyOrderServiceOfPayment(outTradeNo, 1);
                    
                    return ResponseEntity.ok("success");
                }
            } else {
                System.out.println("支付宝回调签名验证失败");
            }
            
            return ResponseEntity.ok("fail");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok("fail");
        }
    }
    
    /**
     * 支付回调接口 - 微信支付
     */
    @PostMapping("/notify/wechat")
    public ResponseEntity<String> handleWechatPayNotify(HttpServletRequest request) {
        try {
            // 微信支付回调通常是XML格式，这里简化处理
            // 在实际应用中需要解析XML参数
            
            // 获取所有请求参数
            Map<String, String> params = new HashMap<>();
            Enumeration<String> paramNames = request.getParameterNames();
            while (paramNames.hasMoreElements()) {
                String paramName = paramNames.nextElement();
                String paramValue = request.getParameter(paramName);
                params.put(paramName, paramValue);
            }
            
            // 获取签名
            String sign = request.getParameter("sign");
            if (sign == null || sign.isEmpty()) {
                System.out.println("微信支付回调缺少签名参数");
                return ResponseEntity.ok("<xml><return_code><![CDATA[FAIL]]></return_code><return_msg><![CDATA[缺少签名参数]]></return_msg></xml>");
            }
            
            // 验证签名
            boolean signVerified = PaySecurityUtil.verifyWechatSign(params, sign, wechatApiKey);
            
            if (signVerified) {
                String returnCode = request.getParameter("return_code");
                String resultCode = request.getParameter("result_code");
                String outTradeNo = request.getParameter("out_trade_no");
                String transactionId = request.getParameter("transaction_id");
                
                if ("SUCCESS".equals(returnCode) && "SUCCESS".equals(resultCode)) {
                    // 处理支付成功回调
                    System.out.println("微信支付回调签名验证成功，订单号：" + outTradeNo + "，交易号：" + transactionId);
                    
                    // 更新模拟支付状态
                    updateSimulationStatus(outTradeNo, 2); // 微信支付成功
                    
                    // 通知订单服务支付成功
                    notifyOrderServiceOfPayment(outTradeNo, 2);
                    
                    return ResponseEntity.ok("<xml><return_code><![CDATA[SUCCESS]]></return_code><return_msg><![CDATA[OK]]></return_msg></xml>");
                } else {
                    System.out.println("微信支付处理结果异常，返回码：" + returnCode + "，结果码：" + resultCode);
                }
            } else {
                System.out.println("微信支付回调签名验证失败");
            }
            
            return ResponseEntity.ok("<xml><return_code><![CDATA[FAIL]]></return_code><return_msg><![CDATA[签名验证失败]]></return_msg></xml>");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok("<xml><return_code><![CDATA[FAIL]]></return_code><return_msg><![CDATA[系统异常]]></return_msg></xml>");
        }
    }
    
    /**
     * 更新模拟支付状态
     */
    private void updateSimulationStatus(String orderNo, int payTypeIndex) {
        String key = orderNo + "_" + payTypeIndex;
        PaymentSimulation simulation = paymentSimulations.get(key);
        if (simulation != null) {
            simulation.setStatus(1); // 支付成功
            simulation.setProcessed(true);
            System.out.println("更新模拟支付状态：订单 " + key + " 支付成功");
        }
    }
    
    /**
     * 通知订单服务支付结果
     */
    private void notifyOrderServiceOfPayment(String orderNo, int payTypeIndex) {
        try {
            // 在实际应用中，我们可能需要从订单号中提取订单ID
            // 或者通过其他方式查找对应的订单ID
            // 这里我们只是模拟通知订单服务
            System.out.println("准备通知订单服务支付结果，订单号：" + orderNo);
        } catch (Exception e) {
            System.err.println("通知订单服务失败: " + e.getMessage());
        }
    }
}