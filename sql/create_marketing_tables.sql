-- 创建营销数据库
CREATE DATABASE IF NOT EXISTS drone_marketing CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用营销数据库
USE drone_marketing;

-- 广告位表
DROP TABLE IF EXISTS drone_advertisement;
CREATE TABLE drone_advertisement (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '广告ID',
    name VARCHAR(100) NOT NULL COMMENT '广告位名称',
    position VARCHAR(50) NOT NULL COMMENT '页面位置标识（如：home_top）',
    content_type TINYINT NOT NULL COMMENT '内容类型(1:图片 2:视频 3:HTML)',
    content_url VARCHAR(255) DEFAULT NULL COMMENT '内容URL',
    html_content TEXT DEFAULT NULL COMMENT 'HTML内容',
    link_target VARCHAR(255) DEFAULT NULL COMMENT '跳转目标',
    is_active TINYINT NOT NULL DEFAULT '1' COMMENT '是否启用',
    start_time DATETIME DEFAULT NULL COMMENT '开始展示时间',
    end_time DATETIME DEFAULT NULL COMMENT '结束展示时间',
    sort TINYINT NOT NULL DEFAULT '0' COMMENT '排序',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_position (position),
    KEY idx_active (is_active),
    KEY idx_sort (sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='广告位表';

-- 首页轮播图表
DROP TABLE IF EXISTS drone_banner;
CREATE TABLE drone_banner (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '轮播图ID',
    title VARCHAR(100) NOT NULL COMMENT '标题',
    image_url VARCHAR(255) NOT NULL COMMENT '图片URL',
    video_url VARCHAR(255) DEFAULT NULL COMMENT '视频URL（可选）',
    link_type TINYINT NOT NULL COMMENT '链接类型(1:商品 2:分类 3:自定义URL)',
    link_value VARCHAR(255) NOT NULL COMMENT '链接值（商品ID/分类ID/URL）',
    sort TINYINT NOT NULL DEFAULT '0' COMMENT '排序序号',
    is_active TINYINT NOT NULL DEFAULT '1' COMMENT '是否启用(1:是 0:否)',
    start_time DATETIME DEFAULT NULL COMMENT '展示开始时间',
    end_time DATETIME DEFAULT NULL COMMENT '展示结束时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_sort (sort),
    KEY idx_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='首页轮播图表';

-- 优惠券表
DROP TABLE IF EXISTS drone_coupon;
CREATE TABLE drone_coupon (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '优惠券ID',
    name VARCHAR(100) NOT NULL COMMENT '优惠券名称',
    type TINYINT NOT NULL COMMENT '类型(1:满减 2:折扣 3:无门槛)',
    amount DECIMAL(10,2) NOT NULL COMMENT '优惠金额/折扣率',
    min_amount DECIMAL(10,2) DEFAULT NULL COMMENT '最低消费金额(仅满减券需要)',
    start_time DATETIME NOT NULL COMMENT '有效期开始时间',
    end_time DATETIME NOT NULL COMMENT '有效期结束时间',
    total_count INT NOT NULL COMMENT '发放总量',
    remaining_count INT NOT NULL COMMENT '剩余数量',
    status TINYINT NOT NULL DEFAULT '1' COMMENT '状态(1:未开始 2:进行中 3:已结束)',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_status (status),
    KEY idx_start_time (start_time),
    KEY idx_end_time (end_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

-- 用户优惠券关联表
DROP TABLE IF EXISTS drone_user_coupon;
CREATE TABLE drone_user_coupon (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '关联ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    coupon_id BIGINT NOT NULL COMMENT '优惠券ID',
    status TINYINT NOT NULL DEFAULT '0' COMMENT '状态(0:未使用 1:已使用 2:已过期)',
    order_id BIGINT DEFAULT NULL COMMENT '使用的订单ID',
    use_time DATETIME DEFAULT NULL COMMENT '使用时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    KEY idx_coupon_id (coupon_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券关联表';

-- 视频内容表
DROP TABLE IF EXISTS drone_video;
CREATE TABLE drone_video (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '视频ID',
    title VARCHAR(100) NOT NULL COMMENT '视频标题',
    cover_url VARCHAR(255) DEFAULT NULL COMMENT '封面图URL',
    video_url VARCHAR(255) NOT NULL COMMENT '视频文件URL',
    duration INT DEFAULT NULL COMMENT '视频时长（秒）',
    description TEXT DEFAULT NULL COMMENT '视频描述',
    link_type TINYINT DEFAULT NULL COMMENT '关联类型(1:商品 2:无链接)',
    link_value VARCHAR(255) DEFAULT NULL COMMENT '关联值',
    is_recommend TINYINT NOT NULL DEFAULT '0' COMMENT '是否推荐(1:是 0:否)',
    sort TINYINT NOT NULL DEFAULT '0' COMMENT '排序序号',
    view_count INT NOT NULL DEFAULT '0' COMMENT '播放次数',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_sort (sort),
    KEY idx_recommend (is_recommend),
    KEY idx_view_count (view_count)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频内容表';

-- 页面区块配置表
DROP TABLE IF EXISTS drone_page_block;
CREATE TABLE drone_page_block (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '区块ID',
    page_name VARCHAR(50) NOT NULL COMMENT '页面名称（如：home）',
    block_key VARCHAR(50) NOT NULL COMMENT '区块标识（如：recommend）',
    title VARCHAR(100) NOT NULL COMMENT '区块标题',
    content_type TINYINT NOT NULL COMMENT '内容类型(1:商品列表 2:分类 3:自定义)',
    content_value TEXT NOT NULL COMMENT '内容配置（JSON格式）',
    is_visible TINYINT NOT NULL DEFAULT '1' COMMENT '是否显示',
    sort TINYINT NOT NULL DEFAULT '0' COMMENT '排序',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_page_block (page_name, block_key),
    KEY idx_sort (sort),
    KEY idx_visible (is_visible)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='页面区块配置表';

-- 素材库表
DROP TABLE IF EXISTS drone_media_library;
CREATE TABLE drone_media_library (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '素材ID',
    file_name VARCHAR(100) NOT NULL COMMENT '文件名称',
    file_url VARCHAR(255) NOT NULL COMMENT '文件URL',
    file_type TINYINT NOT NULL COMMENT '文件类型(1:图片 2:视频 3:文档)',
    file_size INT DEFAULT NULL COMMENT '文件大小（KB）',
    category VARCHAR(50) DEFAULT NULL COMMENT '分类（如：banner/product）',
    uploader_id BIGINT NOT NULL COMMENT '上传人ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    PRIMARY KEY (id),
    KEY idx_file_type (file_type),
    KEY idx_category (category),
    KEY idx_uploader_id (uploader_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='素材库表';