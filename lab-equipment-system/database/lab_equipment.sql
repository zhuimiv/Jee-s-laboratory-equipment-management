-- 实验室设备管理系统数据库脚本
CREATE DATABASE IF NOT EXISTS lab_equipment_system;
USE lab_equipment_system;

-- 用户表
CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    real_name VARCHAR(100) NOT NULL,
    role ENUM('admin', 'teacher', 'student') NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(20),
    status TINYINT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 设备分类表
CREATE TABLE equipment_categories (
    id INT PRIMARY KEY AUTO_INCREMENT,
    category_name VARCHAR(100) NOT NULL,
    description TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 设备表
CREATE TABLE equipment (
    id INT PRIMARY KEY AUTO_INCREMENT,
    equipment_name VARCHAR(200) NOT NULL,
    model VARCHAR(100),
    specification TEXT,
    category_id INT,
    price DECIMAL(10,2),
    purchase_date DATE,
    manufacturer VARCHAR(200),
    serial_number VARCHAR(100),
    status ENUM('available', 'borrowed', 'maintenance', 'scraped') DEFAULT 'available',
    location VARCHAR(200),
    description TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES equipment_categories(id)
);

-- 借用记录表
CREATE TABLE borrow_records (
    id INT PRIMARY KEY AUTO_INCREMENT,
    equipment_id INT NOT NULL,
    user_id INT NOT NULL,
    borrow_date DATETIME NOT NULL,
    expected_return_date DATETIME NOT NULL,
    actual_return_date DATETIME,
    status ENUM('pending', 'approved', 'borrowed', 'returned', 'overdue') DEFAULT 'pending',
    purpose TEXT,
    approve_admin_id INT,
    approve_time DATETIME,
    return_condition TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (equipment_id) REFERENCES equipment(id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (approve_admin_id) REFERENCES users(id)
);

-- 维护记录表
CREATE TABLE maintenance_records (
    id INT PRIMARY KEY AUTO_INCREMENT,
    equipment_id INT NOT NULL,
    maintenance_type ENUM('regular', 'repair', 'upgrade') NOT NULL,
    maintenance_date DATE NOT NULL,
    next_maintenance_date DATE,
    description TEXT,
    cost DECIMAL(10,2),
    maintenance_company VARCHAR(200),
    contact_person VARCHAR(100),
    phone VARCHAR(20),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (equipment_id) REFERENCES equipment(id)
);

-- 系统日志表
CREATE TABLE system_logs (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    action VARCHAR(200) NOT NULL,
    ip_address VARCHAR(45),
    user_agent TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 插入初始数据

-- 插入用户数据
-- 默认密码统一为 123456（MD5 加密）以便与 README.md 中的演示账号一致
-- MD5('123456') = e10adc3949ba59abbe56e057f20f883e
INSERT INTO users (username, password, real_name, role, email, phone) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', 'admin', 'admin@school.edu.cn', '13800138001'),
('teacher1', 'e10adc3949ba59abbe56e057f20f883e', '李老师', 'teacher', 'teacher1@school.edu.cn', '13800138002'),
('teacher2', 'e10adc3949ba59abbe56e057f20f883e', '王老师', 'teacher', 'teacher2@school.edu.cn', '13800138003'),
('student1', 'e10adc3949ba59abbe56e057f20f883e', '张三', 'student', 'student1@school.edu.cn', '13800138004'),
('student2', 'e10adc3949ba59abbe56e057f20f883e', '李四', 'student', 'student2@school.edu.cn', '13800138005');

-- 插入设备分类数据
INSERT INTO equipment_categories (category_name, description) VALUES
('计算机设备', '包括台式机、笔记本、服务器等计算设备'),
('实验仪器', '各类实验专用仪器和设备'),
('测量工具', '各种测量工具和仪表'),
('网络设备', '路由器、交换机、网线等网络相关设备'),
('办公设备', '打印机、投影仪、扫描仪等办公设备');

-- 插入设备数据
INSERT INTO equipment (equipment_name, model, specification, category_id, price, purchase_date, manufacturer, serial_number, location, description) VALUES
('戴尔台式机', 'OptiPlex 7090', 'i7-11700/16GB/512GB SSD', 1, 5800.00, '2023-03-15', '戴尔', 'DT20230315001', '实验室A101', '教学用台式计算机'),
('惠普笔记本', 'ProBook 450 G8', 'i5-1135G7/8GB/256GB SSD', 1, 4500.00, '2023-03-15', '惠普', 'NB20230315002', '实验室A102', '教师用笔记本电脑'),
('数字示波器', 'DS1054Z', '4通道 50MHz', 2, 2800.00, '2023-01-20', '普源精电', 'OSC20230120003', '实验室B201', '电子实验用示波器'),
('函数信号发生器', 'DG1022Z', '25MHz 双通道', 2, 2200.00, '2023-01-20', '普源精电', 'SG20230120004', '实验室B202', '信号发生设备'),
('数字万用表', 'UT61E', '四位半精度', 3, 350.00, '2023-02-10', '优利德', 'DM20230210005', '实验室B203', '电子测量仪表'),
('路由器', 'AR2200', '企业级路由器', 4, 8500.00, '2022-12-05', '华为', 'RT20221205006', '网络中心', '网络核心设备'),
('交换机', 'S5720', '24口千兆交换机', 4, 3200.00, '2022-12-05', '华为', 'SW20221205007', '网络中心', '网络交换设备'),
('激光打印机', 'HP 1020', 'A4黑白激光打印机', 5, 1200.00, '2023-04-01', '惠普', 'PR20230401008', '办公室', '文档打印设备'),
('投影仪', 'EB-X05', '3500流明 1024x768', 5, 3800.00, '2023-04-01', '爱普生', 'PJ20230401009', '会议室', '会议演示设备'),
('扫描仪', 'ScanSnap iX500', '双面高速扫描仪', 5, 2800.00, '2023-04-01', '富士通', 'SC20230401010', '办公室', '文档扫描设备');

-- 插入一些借用记录示例数据
INSERT INTO borrow_records (equipment_id, user_id, borrow_date, expected_return_date, status, purpose) VALUES
(3, 4, '2025-10-10 09:00:00', '2025-10-12 17:00:00', 'returned', '电子实验课程使用'),
(4, 4, '2025-10-15 14:00:00', '2025-10-17 16:00:00', 'borrowed', '信号处理实验'),
(5, 5, '2025-10-18 10:00:00', '2025-10-20 12:00:00', 'returned', '电路测量实验');

-- 插入一些维护记录示例数据
INSERT INTO maintenance_records (equipment_id, maintenance_type, maintenance_date, next_maintenance_date, description, cost, maintenance_company, contact_person, phone) VALUES
(1, 'regular', '2025-09-01', '2026-09-01', '系统清理，硬件检测', 200.00, '校内IT部门', '张师傅', '13800138010'),
(3, 'regular', '2025-08-15', '2025-11-15', '校准检测，探头清洁', 150.00, '仪器设备公司', '李工程师', '13800138011'),
(6, 'repair', '2025-07-20', '2025-10-20', '更换电源模块', 800.00, '网络设备公司', '王工程师', '13800138012');

-- 创建一些视图用于数据统计
CREATE VIEW equipment_status_summary AS
SELECT 
    status,
    COUNT(*) as count,
    ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM equipment), 2) as percentage
FROM equipment 
GROUP BY status;

CREATE VIEW category_equipment_count AS
SELECT 
    ec.category_name,
    COUNT(e.id) as equipment_count
FROM equipment_categories ec
LEFT JOIN equipment e ON ec.id = e.category_id
GROUP BY ec.id, ec.category_name;

CREATE VIEW monthly_borrow_stats AS
SELECT 
    DATE_FORMAT(borrow_date, '%Y-%m') as month,
    COUNT(*) as borrow_count,
    SUM(CASE WHEN status = 'returned' THEN 1 ELSE 0 END) as returned_count
FROM borrow_records
GROUP BY DATE_FORMAT(borrow_date, '%Y-%m')
ORDER BY month DESC;

-- 显示创建结果
SELECT '数据库和表创建成功！' as message;
SHOW TABLES;