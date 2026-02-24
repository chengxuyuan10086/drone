package com.yukong.dronecommon.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 支付返回VO
 */
@Data
public class PayVO {
    /**
     * 支付ID
     */
    private Long paymentId;
    
    /**
     * 订单号
     */
    private String orderNo;
    
    /**
     * 支付金额
     */
    private BigDecimal amount;
    
    /**
     * 支付类型
     */
    private Integer payType;
    
    /**
     * 支付参数（如微信prepay_id或支付宝form表单）
     */
    private String payParams;
    
    /**
     * 二维码URL（用于扫码支付）
     */
    private String qrCodeUrl;
    
    /**
     * 是否需要跳转
     */
    private Boolean needRedirect;
    
    /**
     * 跳转URL
     */
    private String redirectUrl;
}