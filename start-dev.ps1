#!/usr/bin/env pwsh
# ========== 星座情绪陪伴APP - PowerShell 启动脚本 ==========
# 此脚本用于 Windows PowerShell 5.1+ 本地开发环境快速启动
# 前提条件: Java 17, Maven 3.6+, MySQL 8.0+

Write-Host ""
Write-Host "======================================" -ForegroundColor Cyan
Write-Host "  星座情绪陪伴APP - 启动助手" -ForegroundColor Cyan
Write-Host "======================================" -ForegroundColor Cyan
Write-Host ""

# 检查 Java
Write-Host "[1/5] 检查 Java 版本..." -ForegroundColor Yellow
try {
    $javaVersion = java -version 2>&1 | Select-String "version"
    Write-Host "✅ Java 已安装: $javaVersion" -ForegroundColor Green
} catch {
    Write-Host "❌ 未找到 Java，请确保 JDK 17 已安装" -ForegroundColor Red
    Read-Host "按 Enter 退出"
    exit 1
}

# 检查 Maven
Write-Host "[2/5] 检查 Maven 版本..." -ForegroundColor Yellow
try {
    mvn -version | Out-Null
    Write-Host "✅ Maven 已安装" -ForegroundColor Green
} catch {
    Write-Host "❌ 未找到 Maven，请确保 Maven 3.6+ 已安装" -ForegroundColor Red
    Read-Host "按 Enter 退出"
    exit 1
}

# 检查 MySQL
Write-Host "[3/5] 检查 MySQL 连接..." -ForegroundColor Yellow
try {
    mysql -u root -p"root" -e "SELECT 1" 2>$null
    Write-Host "✅ MySQL 连接成功" -ForegroundColor Green
} catch {
    Write-Host "⚠️  MySQL 连接失败" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "请检查:" -ForegroundColor Yellow
    Write-Host "  1. MySQL 服务是否运行?" -ForegroundColor Cyan
    Write-Host "     net start MySQL80" -ForegroundColor Gray
    Write-Host "  2. 用户名/密码是否正确? 默认: root/root" -ForegroundColor Cyan
    Write-Host ""
    $continue = Read-Host "是否继续? (y/n)"
    if ($continue -ne "y") {
        exit 1
    }
}

# 清理编译文件
Write-Host "[4/5] 清理编译文件..." -ForegroundColor Yellow
mvn clean 2>&1 | Out-Null
Write-Host "✅ 清理完成" -ForegroundColor Green

# 编译并启动
Write-Host "[5/5] 编译并启动应用..." -ForegroundColor Yellow
Write-Host ""
Write-Host "启动参数: spring.profiles.active=dev" -ForegroundColor Cyan
Write-Host ""

mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"

Read-Host "按 Enter 退出"
