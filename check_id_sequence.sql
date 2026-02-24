-- 查看user表的结构
DESCRIBE user;

-- 查看user表的自增序列当前值
SELECT AUTO_INCREMENT FROM information_schema.TABLES WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'user';

-- 查看user表的所有数据，按id排序
SELECT id, name FROM user ORDER BY id DESC;