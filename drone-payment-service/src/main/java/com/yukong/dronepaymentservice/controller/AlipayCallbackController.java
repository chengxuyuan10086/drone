package com.yukong.dronepaymentservice.controller;

import com.yukong.dronepaymentservice.service.PaymentService;
import com.yukong.dronepaymentservice.util.AlipayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付宝回调控制器
 */
@RestController
@RequestMapping("/api/payments/alipay")
public class AlipayCallbackController {

    private static final Logger logger = LoggerFactory.getLogger(AlipayCallbackController.class);

    @Autowired
    private PaymentService paymentService;

    @Value("${alipay.public-key:MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA}")
    private String alipayPublicKey;

    @Value("${alipay.charset:UTF-8}")
    private String alipayCharset;

    @Value("${alipay.sign-type:RSA2}")
    private String alipaySignType;

    /**
     * 处理支付宝异步回调通知
     * @param request 回调请求
     * @return 回调响应
     */
    @PostMapping("/callback")
    public String handleCallback(HttpServletRequest request) {
        try {
            logger.info("收到支付宝异步回调通知");

            // 获取回调参数
            Map<String, String> params = getCallbackParams(request);

            // 验证签名
            boolean signVerified = AlipayUtils.verifySign(params, alipayPublicKey, alipayCharset, alipaySignType);
            if (!signVerified) {
                logger.error("支付宝回调签名验证失败");
                return "failure";
            }

            // 获取回调参数
            String outTradeNo = params.get("out_trade_no");
            String tradeNo = params.get("trade_no");
            String tradeStatus = params.get("trade_status");
            String totalAmount = params.get("total_amount");

            logger.info("支付宝回调参数: out_trade_no={}, trade_no={}, trade_status={}, total_amount={}",
                    outTradeNo, tradeNo, tradeStatus, totalAmount);

            // 处理支付状态
            if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                // 支付成功，更新支付状态
                // 这里需要根据实际的订单号和支付类型查询支付记录
                // 简化处理，实际项目中需要更详细的逻辑
                logger.info("支付宝支付成功，订单号: {}", outTradeNo);
                
                // 这里需要根据outTradeNo查询支付记录，然后更新状态
                // 由于我们的支付记录中可能没有存储订单号，这里需要调整
                // 暂时返回成功，实际项目中需要实现完整的逻辑
            } else {
                logger.info("支付宝支付失败，订单号: {}, 状态: {}", outTradeNo, tradeStatus);
            }

            // 返回成功
            return "success";
        } catch (Exception e) {
            logger.error("处理支付宝回调失败: {}", e.getMessage());
            return "failure";
        }
    }

    /**
     * 获取回调参数
     * @param request 请求对象
     * @return 回调参数
     */
    private Map<String, String> getCallbackParams(HttpServletRequest request) {
        Map<String, String> params = new HashMap<>();
        Map<String, String[]> requestParams = request.getParameterMap();
        for (String name : requestParams.keySet()) {
            String[] values = requestParams.get(name);
            String valueStr = "";
            for (int i = 0; i < values.length; i++) {
                valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
            }
            params.put(name, valueStr);
        }
        return params;
    }
}
