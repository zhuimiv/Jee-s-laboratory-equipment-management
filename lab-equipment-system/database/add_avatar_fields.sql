-- 为 users 表添加头像相关字段
ALTER TABLE users
ADD COLUMN avatar_path VARCHAR(255) DEFAULT NULL,
ADD COLUMN avatar_status ENUM('pending','approved','rejected') DEFAULT 'pending',
ADD COLUMN avatar_review_by INT DEFAULT NULL,
ADD COLUMN avatar_review_time DATETIME DEFAULT NULL;

-- 如果需要，可以在此处添加索引或外键约束（avatar_review_by -> users.id）
-- ALTER TABLE users ADD CONSTRAINT fk_avatar_review_by FOREIGN KEY (avatar_review_by) REFERENCES users(id);
