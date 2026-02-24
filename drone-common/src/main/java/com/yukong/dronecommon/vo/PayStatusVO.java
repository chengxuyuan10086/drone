package com.yukong.dronecommon.vo;

import lombok.Data;

/**
 * 支付状态查询返回VO
 */
@Data
public class PayStatusVO {
    /**
     * 支付ID
     */
    private Long paymentId;
    
    /**
     * 订单号
     */
    private String orderNo;
    
    /**
     * 支付状态 (0:未支付, 1:支付成功, 2:支付失败, 3:已取消, 4:退款中)
     */
    private Integer status;
    
    /**
     * 支付状态描述
     */
    private String statusDesc;
    
    /**
     * 第三方交易号
     */
    private String transactionId;
    
    /**
     * 支付时间
     */
    private String payTime;
}