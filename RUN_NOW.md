# 🎬 立即行动方案 - 3分钟快速启动

## ⚡ 最快路径: 无需修改任何配置，按顺序执行即可

---

## 第1步: 验证环境 (2分钟)

打开PowerShell，逐行执行：

```powershell
# 检查Java版本（应该是17+）
java -version

# 检查Maven
mvn -version

# 检查MySQL
mysql -u root -p020805 -e "SELECT 1;"
```

**所有命令都输出成功信息？** ✅ 继续下一步

---

## 第2步: 创建数据库 (1分钟)

```powershell
# 一行命令创建数据库
mysql -u root -p020805 -e "CREATE DATABASE IF NOT EXISTS constellation_emotion CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 验证创建成功
mysql -u root -p020805 -e "SHOW DATABASES;" | findstr constellation_emotion
```

**看到数据库名出现？** ✅ 继续下一步

---

## 第3步: 启动应用 (1分钟)

```powershell
# 进入项目目录
cd D:\workSpace\javaWorkSpace\star

# 清理旧编译文件并编译
mvn clean install -DskipTests

# 启动应用
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

**看到这行日志？** ✅ 启动成功！

```
Tomcat started on port(s): 8082 (http) with context path '/api'
Started BusBookingSystemApplication in X.XXX seconds
```

---

## 现在你可以:

✅ 访问API: http://localhost:8082/api/

✅ 查看日志: 了解应用详情

✅ 开始开发: 修改代码后按 Ctrl+C 重启

---

## 🎯 遇到问题?

### 问题1: "Access denied"
```powershell
# 检查MySQL是否运行
mysql -u root -p020805 -e "SELECT 1;"

# 如果不行，修改密码试试
mysql -u root -e "ALTER USER 'root'@'localhost' IDENTIFIED BY '020805';"
```

### 问题2: "Java version too low"
```powershell
# 升级JDK到17以上
# https://www.oracle.com/java/technologies/downloads/#java17
```

### 问题3: Maven 下载很慢
```powershell
# 编辑 ~/.m2/settings.xml，添加阿里镜像
# 详见 ENGINEERING_CONFIG.md
```

### 问题4: 其他错误
```
👉 查看 ENGINEERING_CONFIG.md 第八部分详细排查
```

---

## ✨ 启动成功后的下一步

### 立即:
1. 查看应用日志
2. 打开 http://localhost:8082/api/
3. 测试一个简单的API

### 今天内:
1. 阅读 START_HERE.md 了解项目
2. 浏览 QUICK_CONFIG.md 快速配置指南
3. 探索项目源代码结构

### 本周内:
1. 开始开发核心认证模块
2. 编写Entity和Repository
3. 创建Controller和Service

---

## 📋 配置信息速查

| 配置 | 值 |
|------|-----|
| 数据库 | MySQL localhost:3306 |
| 数据库名 | constellation_emotion |
| 用户名 | root |
| 密码 | 020805 |
| API端口 | 8082 |
| API路径 | /api |
| JDK版本 | 17+ |

**所有配置都已预设置，无需修改！**

---

## 🎉 现在就开始吧！

```powershell
cd D:\workSpace\javaWorkSpace\star
mvn clean install -DskipTests
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

**成功启动后:** 打开 http://localhost:8082/api/

---

**遇到任何问题?** 
👉 查看项目根目录的文档文件获取帮助
