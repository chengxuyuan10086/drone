-- 创建库存数据库
CREATE DATABASE IF NOT EXISTS drone_inventory CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用库存数据库
USE drone_inventory;

-- SKU库存表
DROP TABLE IF EXISTS drone_sku_stock;
CREATE TABLE drone_sku_stock (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '库存ID',
    sku_id BIGINT NOT NULL COMMENT 'SKU ID',
    current_stock INT NOT NULL DEFAULT '0' COMMENT '当前库存数量',
    stock_threshold INT NOT NULL DEFAULT '10' COMMENT '库存预警阈值',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sku_id (sku_id),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='SKU库存表';

-- 库存操作日志表
DROP TABLE IF EXISTS drone_stock_log;
CREATE TABLE drone_stock_log (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    sku_id BIGINT NOT NULL COMMENT 'SKU ID',
    change_amount INT NOT NULL COMMENT '库存变动数量(正:增加 负:减少)',
    current_stock INT NOT NULL COMMENT '变动后库存',
    operation_type TINYINT NOT NULL COMMENT '操作类型(1:订单扣减 2:手动调整 3:退货入库)',
    order_id BIGINT DEFAULT NULL COMMENT '关联订单ID',
    operator VARCHAR(50) NOT NULL COMMENT '操作人',
    remark VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_sku_id (sku_id),
    KEY idx_order_id (order_id),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存操作日志表';