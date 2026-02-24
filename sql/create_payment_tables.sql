-- 使用订单数据库（支付记录与订单在同一数据库中）
USE drone_order;

-- 支付记录表
DROP TABLE IF EXISTS drone_payment;
CREATE TABLE drone_payment (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '支付ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    order_no VARCHAR(32) NOT NULL COMMENT '订单编号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    payment_type TINYINT NOT NULL COMMENT '支付方式(1:支付宝 2:微信 3:银联)',
    transaction_id VARCHAR(64) DEFAULT NULL COMMENT '第三方交易号',
    payment_amount DECIMAL(10,2) NOT NULL COMMENT '支付金额',
    payment_status TINYINT NOT NULL COMMENT '支付状态(0:未支付 1:支付成功 2:支付失败 3:已退款)',
    payment_time DATETIME DEFAULT NULL COMMENT '支付时间',
    callback_content TEXT DEFAULT NULL COMMENT '回调内容',
    callback_time DATETIME DEFAULT NULL COMMENT '回调时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_order_id (order_id),
    KEY idx_order_no (order_no),
    KEY idx_transaction_id (transaction_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';