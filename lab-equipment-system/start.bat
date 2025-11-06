@echo off
echo 正在启动实验室设备管理系统...
echo.

REM 检查Java环境
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo 错误：未找到Java运行环境，请先安装JDK 8或更高版本
    pause
    exit /b 1
)

REM 检查Maven环境
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo 错误：未找到Maven环境，请先安装Maven
    pause
    exit /b 1
)

echo 开始编译项目...
call mvn clean compile
if %errorlevel% neq 0 (
    echo 错误：项目编译失败
    pause
    exit /b 1
)

echo.
echo 编译完成，正在启动Tomcat服务器...
echo.
echo 系统将在 http://localhost:8080/lab-equipment-system 访问
echo 默认账号：
echo   管理员：admin / 123456
echo   教师：teacher1 / 123456  
echo   学生：student1 / 123456
echo.
echo 按 Ctrl+C 停止服务器

REM 启动Tomcat（使用Maven插件）
call mvn tomcat7:run

pause