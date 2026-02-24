-- 创建评价数据库
CREATE DATABASE IF NOT EXISTS drone_review CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用评价数据库
USE drone_review;

-- 评价表
DROP TABLE IF EXISTS drone_comment;
CREATE TABLE drone_comment (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '评价ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    order_no VARCHAR(32) NOT NULL COMMENT '订单编号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    product_id BIGINT NOT NULL COMMENT '产品ID',
    product_type TINYINT NOT NULL COMMENT '产品类型(1:无人机 2:配件)',
    product_name VARCHAR(100) NOT NULL COMMENT '产品名称',
    rating TINYINT NOT NULL COMMENT '评分(1-5)',
    content TEXT DEFAULT NULL COMMENT '评价内容',
    pictures TEXT DEFAULT NULL COMMENT '评价图片(多张图片URL,逗号分隔)',
    is_anonymous TINYINT NOT NULL DEFAULT '0' COMMENT '是否匿名(0:否 1:是)',
    status TINYINT NOT NULL DEFAULT '0' COMMENT '状态(0:待审核 1:已发布 2:已屏蔽)',
    reply_content TEXT DEFAULT NULL COMMENT '商家回复内容',
    reply_time DATETIME DEFAULT NULL COMMENT '商家回复时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_order_id (order_id),
    KEY idx_product_id (product_id),
    KEY idx_user_id (user_id),
    KEY idx_product_status (product_id, status),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';