@echo off
REM ========== 数据库初始化脚本 ==========
REM 用途: 快速创建本地开发数据库

setlocal enabledelayedexpansion

echo.
echo ======================================
echo  数据库初始化工具
echo ======================================
echo.

echo [*] 连接 MySQL...
mysql -u root -p -e "SELECT 1" >nul 2>&1
if errorlevel 1 (
    echo ❌ MySQL 连接失败
    echo.
    echo 请确保:
    echo   1. MySQL 服务正在运行
    echo   2. 用户名为 root
    echo   3. 按提示输入密码
    echo.
    pause
    exit /b 1
)

echo ✅ MySQL 连接成功
echo.

echo [*] 初始化数据库...
echo.

REM 执行初始化脚本
mysql -u root -p < src\main\resources\init-db.sql

if errorlevel 1 (
    echo.
    echo ❌ 数据库初始化失败
    pause
    exit /b 1
)

echo.
echo ✅ 数据库初始化成功!
echo.

echo [*] 验证数据表...
mysql -u root -p -e "USE constellation_emotion; SHOW TABLES;" | find /c "t_"
if errorlevel 1 (
    echo ⚠️  无法验证数据表
) else (
    echo ✅ 数据表创建完成
)

echo.
echo [*] 查看 12 星座数据...
mysql -u root -p -e "USE constellation_emotion; SELECT name, english_name FROM t_constellation LIMIT 3;"

echo.
echo ======================================
echo  初始化完成!
echo ======================================
echo.
pause
