package com.yukong.droneorderservice.pojo.vo;

import com.yukong.droneorderservice.pojo.entity.DroneOrderItem;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class OrderDetailVO {
    /** 订单ID */
    private Long id;
    
    /** 订单编号 */
    private String orderNo;
    
    /** 用户ID */
    private Long userId;
    
    /** 订单总金额 */
    private BigDecimal totalAmount;
    
    /** 实付金额 */
    private BigDecimal paymentAmount;
    
    /** 优惠金额 */
    private BigDecimal discountAmount;
    
    /** 运费 */
    private BigDecimal shippingFee;
    
    /** 支付方式(1:支付宝 2:微信 3:银联) */
    private Integer paymentType;
    
    /** 订单状态(0:待支付 1:已支付待发货 2:已发货 3:已完成 4:已取消 5:已退款) */
    private Integer status;
    
    /** 收货地址 */
    private String shippingAddress;
    
    /** 收货人 */
    private String consignee;
    
    /** 联系电话 */
    private String phone;
    
    /** 订单备注 */
    private String note;
    
    /** 支付时间 */
    private Date paymentTime;
    
    /** 发货时间 */
    private Date shippingTime;
    
    /** 完成时间 */
    private Date completeTime;
    
    /** 创建时间 */
    private Date createTime;
    
    /** 更新时间 */
    private Date updateTime;
    
    /** 订单项列表 */
    private List<DroneOrderItem> items;
}