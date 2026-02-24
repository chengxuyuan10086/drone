-- 创建购物车数据库
CREATE DATABASE IF NOT EXISTS drone_cart CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用购物车数据库
USE drone_cart;

-- 购物车表
DROP TABLE IF EXISTS drone_cart;
CREATE TABLE drone_cart (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '购物车项ID',
    user_id BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    product_id BIGINT UNSIGNED NOT NULL COMMENT '商品 ID',
    quantity INT UNSIGNED NOT NULL DEFAULT 1 COMMENT '商品数量',
    selected TINYINT(1) UNSIGNED DEFAULT 1 COMMENT '是否选中(1:是 0:否)',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_product (user_id, product_id) COMMENT '用户和商品唯一索引',
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';