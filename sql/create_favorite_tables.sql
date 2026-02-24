-- 创建收藏数据库
CREATE DATABASE IF NOT EXISTS drone_favorite CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用收藏数据库
USE drone_favorite;

-- 用户收藏表
DROP TABLE IF EXISTS drone_favorite;
CREATE TABLE drone_favorite (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    spu_id BIGINT NOT NULL COMMENT 'SPU ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_spu (user_id, spu_id),
    KEY idx_user_id (user_id),
    KEY idx_spu_id (spu_id),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏表';