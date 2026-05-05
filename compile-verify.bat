@echo off
REM ========== 星座APP项目重构后编译验证脚本 ==========
REM 用途: 清理并重新编译项目，验证没有编译错误

echo.
echo ========================================
echo  星座情绪陪伴APP - 项目编译验证
echo ========================================
echo.

REM 进入项目目录
cd /d D:\workSpace\javaWorkSpace\star

REM 步骤1: 清理
echo [1/3] 清理旧编译文件...
call mvn clean
if %ERRORLEVEL% neq 0 (
    echo [错误] Maven clean 失败!
    exit /b 1
)

echo.
echo [2/3] 重新编译项目...
call mvn compile
if %ERRORLEVEL% neq 0 (
    echo [错误] Maven compile 失败!
    echo 请检查上面的编译错误信息
    exit /b 1
)

echo.
echo ========================================
echo  ✅ 编译成功!
echo ========================================
echo.
echo 已创建的Entity类:
echo  - User.java (m_user - 用户主表)
echo  - UserAuth.java (t_user_auth - 认证表)
echo  - SmsCode.java (t_sms_code - 验证码表)
echo  - LoginLog.java (t_login_log - 登录日志)
echo  - UserPet.java (t_user_pet - 虚拟玩具)
echo  - EmotionDiary.java (t_emotion_diary - 情绪日记)
echo  - Constellation.java (t_constellation - 星座表)
echo.
echo 下一步: 运行 mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
echo.

pause
