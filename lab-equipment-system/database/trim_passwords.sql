-- trim_passwords.sql
-- 在执行前请备份 users 表（例如：CREATE TABLE users_backup AS SELECT * FROM users;）
-- 此脚本会去除 users.password 字段的前后空白

UPDATE users SET password = TRIM(password) WHERE password IS NOT NULL;

-- 可选：检查是否存在仍然包含空白的记录
SELECT id, username, CONCAT('[' , password , ']') as password_shown FROM users WHERE password LIKE ' %' OR password LIKE '% ';
