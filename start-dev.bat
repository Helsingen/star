@echo off
REM ========== 星座情绪陪伴APP - 本地启动脚本 ==========
REM 此脚本用于Windows本地开发环境快速启动
REM 前提条件: Java 17, Maven 3.6+, MySQL 8.0+

setlocal enabledelayedexpansion

echo.
echo ======================================
echo  星座情绪陪伴APP - 启动助手
echo ======================================
echo.

REM 检查 Java
echo [1/5] 检查 Java 版本...
java -version >nul 2>&1
if errorlevel 1 (
    echo ❌ 未找到 Java，请确保 JDK 17 已安装
    pause
    exit /b 1
)
for /f "tokens=2" %%i in ('java -version 2^>^&1 ^| find "version"') do set JAVA_VERSION=%%i
echo ✅ Java 版本: %JAVA_VERSION%

REM 检查 Maven
echo [2/5] 检查 Maven 版本...
mvn -version >nul 2>&1
if errorlevel 1 (
    echo ❌ 未找到 Maven，请确保 Maven 3.6+ 已安装
    pause
    exit /b 1
)
echo ✅ Maven 已安装

REM 检查 MySQL
echo [3/5] 检查 MySQL 连接...
mysql -u root -p -e "SELECT 1" >nul 2>&1
if errorlevel 1 (
    echo ⚠️  MySQL 连接失败
    echo.
    echo 请检查:
    echo   1. MySQL 服务是否运行? net start MySQL80
    echo   2. 用户名/密码是否正确? 默认: root/root
    echo.
    set /p CONTINUE="是否继续? (y/n): "
    if /i not "!CONTINUE!"=="y" exit /b 1
) else (
    echo ✅ MySQL 连接成功
)

REM 清理编译文件
echo [4/5] 清理编译文件...
call mvn clean >nul 2>&1
echo ✅ 清理完成

REM 编译并启动
echo [5/5] 编译并启动应用...
echo.
echo 启动参数: spring.profiles.active=dev
echo.
call mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"

pause
