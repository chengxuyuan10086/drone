-- 1. 查看user表的结构，确认id字段是否为自增
DESCRIBE user;

-- 2. 查看user表的自增序列当前值
SELECT AUTO_INCREMENT FROM information_schema.TABLES WHERE TABLE_SCHEMA = 'drone_user' AND TABLE_NAME = 'user';

-- 3. 查看user表中最大的id值
SELECT MAX(id) AS max_id FROM user;

-- 4. 如果id字段不是自增，执行以下语句修改为自增
-- ALTER TABLE user MODIFY COLUMN id BIGINT AUTO_INCREMENT PRIMARY KEY;

-- 5. 重置自增序列为当前最大id值+1
-- 注意：将下面的10替换为实际查询到的max_id值+1
-- ALTER TABLE user AUTO_INCREMENT = 10;

-- 6. 查看修改后的自增序列值
-- SELECT AUTO_INCREMENT FROM information_schema.TABLES WHERE TABLE_SCHEMA = 'drone_user' AND TABLE_NAME = 'user';

-- 7. 测试插入一条新数据，查看id是否正确生成
-- INSERT INTO user (name, password, gender, role) VALUES ('test', 'test123', 0, 2);

-- 8. 查看插入的数据
-- SELECT id, name FROM user WHERE name = 'test';

-- 9. 删除测试数据
-- DELETE FROM user WHERE name = 'test';