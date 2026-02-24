package com.yukong.dronecommon.rabbitmq.message;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class OrderMessage implements Serializable {
    private Long orderId;
    private Long userId;
    private BigDecimal totalAmount;
    private Integer orderStatus;
    private List<OrderItemMessage> orderItems;

    @Data
    public static class OrderItemMessage implements Serializable {
        private Long productId;
        private String productName;
        private BigDecimal price;
        private Integer quantity;
    }
}
