-- 直接修复user表的AUTO_INCREMENT计数器
-- 1. 先查看当前的AUTO_INCREMENT值
SELECT AUTO_INCREMENT FROM information_schema.TABLES WHERE TABLE_SCHEMA = 'drone_user' AND TABLE_NAME = 'user';

-- 2. 查看当前表中最大的ID值
SELECT MAX(id) AS max_id FROM user;

-- 3. 直接重置AUTO_INCREMENT为当前最大ID值+1
-- 这个命令会自动将AUTO_INCREMENT设置为当前表中最大ID值+1
ALTER TABLE user AUTO_INCREMENT = 1;

-- 4. 再次查看AUTO_INCREMENT值，确认已修复
SELECT AUTO_INCREMENT FROM information_schema.TABLES WHERE TABLE_SCHEMA = 'drone_user' AND TABLE_NAME = 'user';

-- 5. 测试插入一条新数据
INSERT INTO user (name, password, gender, role, create_time, update_time) VALUES ('test_user', 'test123', 0, 2, NOW(), NOW());

-- 6. 查看插入的数据，确认ID是否正确生成
SELECT id, name FROM user WHERE name = 'test_user';

-- 7. 删除测试数据
DELETE FROM user WHERE name = 'test_user';