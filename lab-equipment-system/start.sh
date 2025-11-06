#!/bin/bash

echo "正在启动实验室设备管理系统..."
echo

# 检查Java环境
if ! command -v java &> /dev/null; then
    echo "错误：未找到Java运行环境，请先安装JDK 8或更高版本"
    exit 1
fi

# 检查Maven环境
if ! command -v mvn &> /dev/null; then
    echo "错误：未找到Maven环境，请先安装Maven"
    exit 1
fi

echo "开始编译项目..."
mvn clean compile

if [ $? -ne 0 ]; then
    echo "错误：项目编译失败"
    exit 1
fi

echo
echo "编译完成，正在启动Tomcat服务器..."
echo
echo "系统将在 http://localhost:8080/lab-equipment-system 访问"
echo "默认账号："
echo "  管理员：admin / 123456"
echo "  教师：teacher1 / 123456"
echo "  学生：student1 / 123456"
echo
echo "按 Ctrl+C 停止服务器"

# 启动Tomcat（使用Maven插件）
mvn tomcat7:run