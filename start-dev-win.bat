@echo off
REM 星座情绪陪伴APP - 开发启动脚本

echo.
echo ============================================
echo   Constellation Emotion Companion App
echo   开发环境启动脚本
echo ============================================
echo.

REM 设置Java环境
set JAVA_HOME=C:\Users\Administrator\.jdks\jbr-17.0.14
set PATH=%JAVA_HOME%\bin;%PATH%

REM 检查Java版本
echo [INFO] 检查Java版本...
java -version

echo.
echo [INFO] 启动参数:
echo   - Spring Profile: dev
echo   - MySQL: localhost:3306/constellation_emotion
echo   - Server Port: 8082
echo   - API Context: /api
echo.

REM 清理并编译
echo [INFO] 清理并编译项目...
call mvnw.cmd clean compile -DskipTests
if errorlevel 1 (
    echo [ERROR] 编译失败！
    exit /b 1
)

echo.
echo [INFO] 编译成功！启动应用...
echo.

REM 启动应用
call mvnw.cmd spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"

pause
