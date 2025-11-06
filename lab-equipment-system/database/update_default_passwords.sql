-- 更新现有数据库中演示账号的密码为 MD5('123456')（哈希为 e10adc3949ba59abbe56e057f20f883e）
-- 在命令行中运行示例（Windows PowerShell）:
-- mysql -u root -p123456 lab_equipment_system < database/update_default_passwords.sql

UPDATE users SET password='e10adc3949ba59abbe56e057f20f883e' WHERE username IN ('admin','teacher1','teacher2','student1','student2');

-- 可选：确认变更
SELECT id, username, password, status FROM users WHERE username IN ('admin','teacher1','teacher2','student1','student2');
