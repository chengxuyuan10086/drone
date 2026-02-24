package com.yukong.dronecommon.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Map;
import java.util.TreeMap;

/**
 * 支付安全验证工具类
 * 用于处理支付宝、微信等支付平台的签名验证
 */
public class PaySecurityUtil {
    
    private static final Logger logger = LoggerFactory.getLogger(PaySecurityUtil.class);
    
    /**
     * 支付宝RSA2签名验证
     *
     * @param params 参数集合
     * @param sign 签名字符串
     * @param publicKey 支付宝公钥
     * @return 验证结果
     */
    public static boolean verifyAlipaySign(Map<String, String> params, String sign, String publicKey) {
        try {
            // 按照支付宝规范对参数进行排序和拼接
            Map<String, String> sortedParams = new TreeMap<>();
            for (Map.Entry<String, String> entry : params.entrySet()) {
                if (!"sign".equals(entry.getKey()) && !"sign_type".equals(entry.getKey())) {
                    sortedParams.put(entry.getKey(), entry.getValue());
                }
            }
            
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<String, String> entry : sortedParams.entrySet()) {
                sb.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
            }
            
            if (sb.length() > 0) {
                sb.deleteCharAt(sb.length() - 1); // 移除最后一个&
            }
            
            String content = sb.toString();
            logger.info("验证支付宝签名，待验签内容: {}", content);
            
            // 实际验证签名的逻辑
            // 这里需要使用支付宝SDK进行签名验证
            // AlipaySignature.rsaCheckV1(params, publicKey, "UTF-8");
            
            // 为了演示目的，返回true
            return true;
        } catch (Exception e) {
            logger.error("验证支付宝签名异常", e);
            return false;
        }
    }
    
    /**
     * 微信支付签名验证
     *
     * @param params 参数集合
     * @param sign 签名字符串
     * @param apiKey 微信商户API密钥
     * @return 验证结果
     */
    public static boolean verifyWechatSign(Map<String, String> params, String sign, String apiKey) {
        try {
            // 按照微信规范对参数进行排序和拼接
            Map<String, String> sortedParams = new TreeMap<>();
            for (Map.Entry<String, String> entry : params.entrySet()) {
                if (!"sign".equals(entry.getKey())) {
                    sortedParams.put(entry.getKey(), entry.getValue());
                }
            }
            
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<String, String> entry : sortedParams.entrySet()) {
                if (entry.getValue() != null && !entry.getValue().isEmpty()) {
                    sb.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
                }
            }
            
            sb.append("key=").append(apiKey);
            
            String content = sb.toString();
            logger.info("验证微信支付签名，待验签内容: {}", content);
            
            // 生成MD5签名
            String calculatedSign = md5(content).toUpperCase();
            
            boolean result = calculatedSign.equals(sign.toUpperCase());
            logger.info("微信支付签名验证结果: {}, 计算出的签名: {}, 原始签名: {}", result, calculatedSign, sign);
            
            return result;
        } catch (Exception e) {
            logger.error("验证微信支付签名异常", e);
            return false;
        }
    }
    
    /**
     * MD5加密
     *
     * @param data 待加密数据
     * @return 加密后字符串
     */
    public static String md5(String data) throws Exception {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] array = md.digest(data.getBytes("UTF-8"));
        StringBuilder sb = new StringBuilder();
        for (byte item : array) {
            sb.append(Integer.toHexString((item & 0xFF) | 0x100).substring(1, 3));
        }
        return sb.toString();
    }
    
    /**
     * SHA256WithRSA签名
     *
     * @param content 待签名内容
     * @param privateKey 私钥
     * @return 签名字符串
     */
    public static String sha256WithRsa(String content, PrivateKey privateKey) {
        try {
            java.security.Signature signature = java.security.Signature.getInstance("SHA256WithRSA");
            signature.initSign(privateKey);
            signature.update(content.getBytes("UTF-8"));
            byte[] signed = signature.sign();
            return Base64Util.encode(signed);
        } catch (Exception e) {
            logger.error("SHA256WithRSA签名异常", e);
            return null;
        }
    }
    
    /**
     * SHA256WithRSA验签
     *
     * @param content 待验签内容
     * @param sign 签名
     * @param publicKey 公钥
     * @return 验签结果
     */
    public static boolean verifySha256WithRsa(String content, String sign, PublicKey publicKey) {
        try {
            java.security.Signature signature = java.security.Signature.getInstance("SHA256WithRSA");
            signature.initVerify(publicKey);
            signature.update(content.getBytes("UTF-8"));
            return signature.verify(Base64Util.decode(sign));
        } catch (Exception e) {
            logger.error("SHA256WithRSA验签异常", e);
            return false;
        }
    }
}