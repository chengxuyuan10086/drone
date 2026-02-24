-- 创建订单数据库
CREATE DATABASE IF NOT EXISTS drone_order CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用订单数据库
USE drone_order;

-- 订单表
DROP TABLE IF EXISTS drone_order;
CREATE TABLE drone_order (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(32) NOT NULL COMMENT '订单编号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    payment_amount DECIMAL(10,2) NOT NULL COMMENT '实付金额',
    discount_amount DECIMAL(10,2) DEFAULT '0.00' COMMENT '优惠金额',
    shipping_fee DECIMAL(10,2) DEFAULT '0.00' COMMENT '运费',
    payment_type TINYINT DEFAULT NULL COMMENT '支付方式(1:支付宝 2:微信 3:银联)',
    status TINYINT NOT NULL COMMENT '订单状态(0:待支付 1:已支付待发货 2:已发货 3:已完成 4:已取消 5:已退款)',
    shipping_address VARCHAR(255) NOT NULL COMMENT '收货地址',
    consignee VARCHAR(50) NOT NULL COMMENT '收货人',
    phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    note VARCHAR(500) DEFAULT NULL COMMENT '订单备注',
    payment_time DATETIME DEFAULT NULL COMMENT '支付时间',
    shipping_time DATETIME DEFAULT NULL COMMENT '发货时间',
    complete_time DATETIME DEFAULT NULL COMMENT '完成时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY idx_order_no (order_no),
    KEY idx_user_id (user_id),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单明细表
DROP TABLE IF EXISTS drone_order_item;
CREATE TABLE drone_order_item (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单明细ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    order_no VARCHAR(32) NOT NULL COMMENT '订单编号',
    product_id BIGINT NOT NULL COMMENT '产品ID',
    product_name VARCHAR(100) NOT NULL COMMENT '产品名称',
    product_image VARCHAR(255) DEFAULT NULL COMMENT '产品图片',
    product_type TINYINT NOT NULL COMMENT '产品类型(1:无人机 2:配件)',
    product_spec VARCHAR(255) DEFAULT NULL COMMENT '规格属性(JSON格式)',
    price DECIMAL(10,2) NOT NULL COMMENT '单价',
    quantity INT NOT NULL COMMENT '购买数量',
    total_price DECIMAL(10,2) NOT NULL COMMENT '总价',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_order_id (order_id),
    KEY idx_order_no (order_no),
    KEY idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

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
    UNIQUE KEY idx_order_id (order_id),
    KEY idx_order_no (order_no),
    KEY idx_transaction_id (transaction_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';

-- 物流信息表
DROP TABLE IF EXISTS drone_shipping;
CREATE TABLE drone_shipping (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '物流ID',
    order_id BIGINT UNSIGNED NOT NULL COMMENT '订单ID',
    shipping_company VARCHAR(50) NOT NULL COMMENT '物流公司',
    shipping_no VARCHAR(50) NOT NULL COMMENT '物流单号',
    shipping_status TINYINT(3) UNSIGNED DEFAULT 0 COMMENT '物流状态(0:待发货 1:已发货 2:运输中 3:已签收)',
    shipping_time DATETIME DEFAULT NULL COMMENT '发货时间',
    receive_time DATETIME DEFAULT NULL COMMENT '签收时间',
    tracking_info TEXT DEFAULT NULL COMMENT '物流跟踪信息(JSON格式)',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_id (order_id),
    KEY idx_shipping_no (shipping_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物流信息表';