-- 使用收藏数据库
USE drone_favorite;

-- 用户收藏表示例数据
INSERT INTO drone_favorite (id, user_id, spu_id, create_time, update_time) VALUES
(1, 1, 1, NOW(), NOW()),
(2, 1, 2, NOW(), NOW()),
(3, 2, 1, NOW(), NOW()),
(4, 2, 3, NOW(), NOW());