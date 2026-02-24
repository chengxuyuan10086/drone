package com.yukong.dronepaymentservice.util;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeWapPayRequest;
import com.alipay.api.response.AlipayTradePagePayResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 支付宝工具类
 */
public class AlipayUtils {

    private static final Logger logger = LoggerFactory.getLogger(AlipayUtils.class);

    /**
     * 创建支付宝客户端
     * @param gatewayUrl 网关地址
     * @param appId 应用ID
     * @param privateKey 应用私钥
     * @param format 格式
     * @param charset 字符集
     * @param alipayPublicKey 支付宝公钥
     * @param signType 签名类型
     * @return 支付宝客户端
     */
    public static AlipayClient createAlipayClient(
            String gatewayUrl,
            String appId,
            String privateKey,
            String format,
            String charset,
            String alipayPublicKey,
            String signType) {
        return new DefaultAlipayClient(
                gatewayUrl,
                appId,
                privateKey,
                format,
                charset,
                alipayPublicKey,
                signType
        );
    }

    /**
     * 生成电脑网站支付参数
     * @param alipayClient 支付宝客户端
     * @param outTradeNo 订单号
     * @param totalAmount 金额
     * @param subject 商品名称
     * @param returnUrl 同步回调地址
     * @param notifyUrl 异步回调地址
     * @return 支付表单HTML
     * @throws AlipayApiException 支付宝API异常
     */
    public static String generatePcPayParams(
            AlipayClient alipayClient,
            String outTradeNo,
            String totalAmount,
            String subject,
            String returnUrl,
            String notifyUrl) throws AlipayApiException {
        // 创建支付请求
        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        request.setReturnUrl(returnUrl);
        request.setNotifyUrl(notifyUrl);

        // 设置业务参数
        String bizContent = "{" +
                "\"out_trade_no\":\"" + outTradeNo + "\"," +
                "\"total_amount\":\"" + totalAmount + "\"," +
                "\"subject\":\"" + subject + "\"," +
                "\"product_code\":\"FAST_INSTANT_TRADE_PAY\"" +
                "}";
        request.setBizContent(bizContent);

        // 调用SDK生成表单
        AlipayTradePagePayResponse response = alipayClient.pageExecute(request);
        if (response.isSuccess()) {
            return response.getBody();
        } else {
            logger.error("生成支付宝支付参数失败: {}", response.getMsg());
            throw new AlipayApiException("生成支付宝支付参数失败: " + response.getMsg());
        }
    }

    /**
     * 生成手机网站支付参数
     * @param alipayClient 支付宝客户端
     * @param outTradeNo 订单号
     * @param totalAmount 金额
     * @param subject 商品名称
     * @param returnUrl 同步回调地址
     * @param notifyUrl 异步回调地址
     * @return 支付链接
     * @throws AlipayApiException 支付宝API异常
     */
    public static String generateWapPayParams(
            AlipayClient alipayClient,
            String outTradeNo,
            String totalAmount,
            String subject,
            String returnUrl,
            String notifyUrl) throws AlipayApiException {
        // 创建支付请求
        AlipayTradeWapPayRequest request = new AlipayTradeWapPayRequest();
        request.setReturnUrl(returnUrl);
        request.setNotifyUrl(notifyUrl);

        // 设置业务参数
        String bizContent = "{" +
                "\"out_trade_no\":\"" + outTradeNo + "\"," +
                "\"total_amount\":\"" + totalAmount + "\"," +
                "\"subject\":\"" + subject + "\"," +
                "\"product_code\":\"QUICK_WAP_WAY\"" +
                "}";
        request.setBizContent(bizContent);

        // 调用SDK生成支付链接
        return alipayClient.pageExecute(request).getBody();
    }

    /**
     * 验证支付宝回调签名
     * @param request 回调请求
     * @param alipayPublicKey 支付宝公钥
     * @param charset 字符集
     * @param signType 签名类型
     * @return 是否验证成功
     */
    public static boolean verifySign(javax.servlet.http.HttpServletRequest request, String alipayPublicKey, String charset, String signType) {
        try {
            // 获取支付宝回调的所有参数
            java.util.Map<String, String> params = new java.util.HashMap<>();
            java.util.Enumeration<String> parameterNames = request.getParameterNames();
            while (parameterNames.hasMoreElements()) {
                String parameterName = parameterNames.nextElement();
                params.put(parameterName, request.getParameter(parameterName));
            }

            // 调用SDK验证签名
            return com.alipay.api.internal.util.AlipaySignature.rsaCheckV1(
                    params,
                    alipayPublicKey,
                    charset,
                    signType
            );
        } catch (Exception e) {
            logger.error("验证支付宝签名失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 验证支付宝回调签名（重载方法）
     * @param params 回调参数
     * @param alipayPublicKey 支付宝公钥
     * @param charset 字符集
     * @param signType 签名类型
     * @return 是否验证成功
     */
    public static boolean verifySign(java.util.Map<String, String> params, String alipayPublicKey, String charset, String signType) {
        try {
            // 调用SDK验证签名
            return com.alipay.api.internal.util.AlipaySignature.rsaCheckV1(
                    params,
                    alipayPublicKey,
                    charset,
                    signType
            );
        } catch (Exception e) {
            logger.error("验证支付宝签名失败: {}", e.getMessage());
            return false;
        }
    }
}
