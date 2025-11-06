@echo off
echo 正在初始化实验室设备管理系统数据库...
echo.

REM 检查MySQL环境
mysql --version >nul 2>&1
if %errorlevel% neq 0 (
    echo 错误：未找到MySQL环境，请先安装MySQL并配置环境变量
    pause
    exit /b 1
)

echo 正在创建数据库...
mysql -u root -p123456 < database\lab_equipment.sql

if %errorlevel% neq 0 (
    echo 错误：数据库初始化失败
    echo 请检查：
    echo 1. MySQL服务是否正在运行
    echo 2. 用户名和密码是否正确
    echo 3. 数据库文件路径是否正确
    pause
    exit /b 1
)

echo.
echo 数据库初始化完成！
echo.
echo 数据库信息：
echo   数据库名：lab_equipment_system
echo   用户名：root
echo   密码：123456
echo.
echo 初始数据已插入，包含演示账号：
echo   管理员：admin / 123456
echo   教师：teacher1 / 123456
echo   学生：student1 / 123456
echo.
pause