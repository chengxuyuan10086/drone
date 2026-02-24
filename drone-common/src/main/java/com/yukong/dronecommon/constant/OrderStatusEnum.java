package com.yukong.dronecommon.constant;

/**
 * 订单状态枚举
 */
public enum OrderStatusEnum {
    UNPAID(0, "待支付"),
    PAID(1, "已支付待发货"),
    SHIPPED(2, "已发货"),
    COMPLETED(3, "已完成"),
    CANCELLED(4, "已取消"),
    REFUNDED(5, "已退款");

    private final Integer status;
    private final String desc;

    OrderStatusEnum(Integer status, String desc) {
        this.status = status;
        this.desc = desc;
    }

    public Integer getStatus() {
        return status;
    }

    public String getDesc() {
        return desc;
    }

    public static OrderStatusEnum getByStatus(Integer status) {
        for (OrderStatusEnum orderStatus : values()) {
            if (orderStatus.getStatus().equals(status)) {
                return orderStatus;
            }
        }
        return null;
    }
}