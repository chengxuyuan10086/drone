-- 修复轮播图数据问题
USE drone_marketing;

-- 清空现有轮播图数据（如果有）
DELETE FROM drone_banner;

-- 插入新的轮播图数据，确保时间范围合适
INSERT INTO drone_banner (id, title, image_url, link_type, link_value, sort, is_active, start_time, end_time, create_time, update_time) VALUES
(1, '高性能无人机', 'https://images.unsplash.com/photo-1507668077129-56e32842fceb?w=1200&h=500&fit=crop', 3, 'https://www.example.com/products', 1, 1, '2020-01-01 00:00:00', '2030-12-31 23:59:59', NOW(), NOW()),
(2, '4K超清拍摄', 'https://images.unsplash.com/photo-1507389938040-5174d5410d7d?w=1200&h=500&fit=crop', 1, '1', 2, 1, '2020-01-01 00:00:00', '2030-12-31 23:59:59', NOW(), NOW()),
(3, '智能避障系统', 'https://images.unsplash.com/photo-1516216628859-759d02ac0c7d?w=1200&h=500&fit=crop', 2, '2', 3, 1, '2020-01-01 00:00:00', '2030-12-31 23:59:59', NOW(), NOW());

-- 验证数据插入
SELECT * FROM drone_banner WHERE is_active = 1;