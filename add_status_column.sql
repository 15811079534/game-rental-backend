-- 给 users 表添加 status 字段
ALTER TABLE users ADD COLUMN status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '用户状态：ACTIVE-正常, SUSPENDED-暂停, BANNED-封禁' AFTER phone;

-- 更新现有数据
UPDATE users SET status = 'ACTIVE' WHERE status IS NULL;
