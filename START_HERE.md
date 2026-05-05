# 🎯 星座情绪陪伴APP - 工程本地配置完整方案

## 📋 文档导航

本方案包含以下文档，请按序阅读：

1. **QUICK_CONFIG.md** ← ⭐ 首先阅读 (3分钟快速启动)
2. **ENGINEERING_CONFIG.md** ← 详细技术说明
3. **DATABASE_INIT.md** ← 数据库初始化
4. **PROJECT_SETUP.md** ← 完整项目指南

---

## 🚀 一分钟核心要点

| 问题 | 答案 |
|------|------|
| **JDK版本?** | **17** (必须，Spring Boot 3.3.10要求) |
| **数据库?** | **MySQL 8.x** (本地可用，推荐) |
| **数据库名?** | `constellation_emotion` |
| **DB用户/密码?** | `root` / `020805` |
| **API端口?** | `8082` (http://localhost:8082/api) |
| **需要Redis吗?** | 可选，但推荐装上 |
| **启动命令?** | `mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"` |

---

## ✅ 快速检查清单

运行以下命令，确保环境就绪：

```powershell
# 1. 检查Java版本（应该是17+）
java -version

# 2. 检查Maven（应该有输出）
mvn -version

# 3. 检查MySQL连接（应该输出 1）
mysql -u root -p020805 -e "SELECT 1;"

# 4. 检查Redis连接（可选，应该输出 PONG）
redis-cli ping
```

**所有命令都成功?** ✅ 继续下一步

---

## 🔧 3步启动项目

### 步骤1: 创建数据库 (20秒)

```powershell
mysql -u root -p020805 -e "CREATE DATABASE IF NOT EXISTS constellation_emotion CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
```

### 步骤2: 编译项目 (1-2分钟)

```powershell
cd D:\workSpace\javaWorkSpace\star
mvn clean install -DskipTests
```

### 步骤3: 启动应用 (30秒)

```powershell
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

**看到这行日志表示成功:** ✅
```
Tomcat started on port(s): 8082 (http) with context path '/api'
```

现在访问: http://localhost:8082/api/

---

## 📁 项目结构（关键文件）

```
star/
├── 📄 QUICK_CONFIG.md              ← 3分钟启动指南 ⭐
├── 📄 ENGINEERING_CONFIG.md        ← 完整技术方案
├── 📄 PROJECT_SETUP.md             ← 项目指南
├── 📄 DATABASE_INIT.md             ← DB初始化
│
├── pom.xml                          ← Maven配置 (JDK 17, Spring Boot 3.3.10)
│
├── src/main/resources/
│   ├── application.properties       ← 公共配置
│   ├── application-dev.properties   ← 开发环境配置 ⭐ (已预配置)
│   ├── application-prod.properties  ← 生产环境配置
│   └── init-db.sql                  ← 数据库SQL脚本
│
├── src/main/java/com/busbooking/bus_booking_system/
│   ├── BusBookingSystemApplication.java  ← 启动类
│   ├── controller/                       ← API端点
│   ├── service/                          ← 业务逻辑
│   ├── entity/                           ← JPA实体
│   ├── repository/                       ← 数据访问
│   ├── security/                         ← JWT认证
│   └── config/                           ← 配置类
│
└── start-dev.ps1                    ← 启动脚本 (可选)
```

---

## 🔑 关键配置已预设置

✅ `application-dev.properties` 已正确配置：

```ini
# MySQL连接（已验证）
spring.datasource.url=jdbc:mysql://localhost:3306/constellation_emotion?...
spring.datasource.username=root
spring.datasource.password=020805

# Hibernate自动建表（开发友好）
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# JWT认证（24小时有效期）
jwt.secret=constellation-emotion-secret-key-2024-do-not-use-in-production-please-change-to-strong-key
jwt.expiration=86400000

# API配置（已设置）
server.port=8082
server.servlet.context-path=/api

# Redis可选配置（已配置，但可注释禁用）
spring.data.redis.host=localhost
spring.data.redis.port=6379
```

**不需要修改任何配置，即可启动！**

---

## 🎨 开发流程

### 修改代码后重启

```powershell
# Ctrl+C 停止应用

# 重新启动
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

### 查看SQL日志

应用启动后会自动输出所有SQL语句（已在配置文件中启用）

### 测试API

使用Postman或curl测试API：
```powershell
# 例子：GET请求
curl http://localhost:8082/api/health

# 或使用Postman: http://localhost:8082/api/auth/login
```

---

## ⚠️ 常见问题速解

### Q: "Access denied for user 'root'@'localhost'"
**A:** MySQL密码不对，修改 `application-dev.properties`:
```ini
spring.datasource.password=020805
```

### Q: "Cannot get a connection, pool error Redis"
**A:** Redis未运行或未安装。注释掉 `application-dev.properties` 中的Redis配置

### Q: "Unsupported major.minor version 61"
**A:** Java版本太低，需要JDK 17+
```powershell
java -version  # 检查版本
```

### Q: "Address already in use: bind"
**A:** 端口被占用，修改 `application-dev.properties`:
```ini
server.port=8083
```

### Q: Maven依赖下载很慢
**A:** 配置阿里镜像，编辑 `~/.m2/settings.xml`:
```xml
<mirrors>
  <mirror>
    <id>aliyun</id>
    <mirrorOf>central</mirrorOf>
    <url>https://maven.aliyun.com/repository/central</url>
  </mirror>
</mirrors>
```

---

## 🏗️ 项目架构

```
┌──────────────────────────────────┐
│      Flutter 移动APP             │
└────────────┬─────────────────────┘
             │ HTTP/REST
             ▼
┌──────────────────────────────────┐
│   Spring Boot 3.3.10 后端        │
│  ┌────────────────────────────┐  │
│  │ REST Controller (8082/api) │  │
│  ├────────────────────────────┤  │
│  │ Service Layer (业务逻辑)   │  │
│  ├────────────────────────────┤  │
│  │ JPA Repository (数据访问)  │  │
│  ├────────────────────────────┤  │
│  │ JWT Security (认证)        │  │
│  └────────────────────────────┘  │
└────┬─────────────────────────┬───┘
     │                         │
     ▼                         ▼
┌──────────────────┐   ┌─────────────┐
│ MySQL 8.x        │   │ Redis 7.x   │
│ constellation... │   │ (可选缓存)   │
└──────────────────┘   └─────────────┘
```

---

## 📚 核心技术栈

| 层 | 技术 | 版本 | 说明 |
|----|------|------|------|
| **应用** | Spring Boot | 3.3.10 | 现代Java框架 |
| **ORM** | Spring Data JPA | 3.3.10 | 数据库映射 |
| **安全** | Spring Security + JWT | JJWT 0.12.6 | 无状态认证 |
| **缓存** | Redis | 7.x+ | 可选（用于验证码） |
| **数据库** | MySQL | 8.0+ | 关系型数据库 |
| **构建** | Maven | 3.8.x+ | 项目管理 |
| **JDK** | Java | 17 | **必须** |

---

## 🎯 推荐的后续工作

### 优先级1 (立即开始): 核心认证系统
```
目标: 实现用户注册/登录
文件:
  - src/main/java/com/.../entity/User.java
  - src/main/java/com/.../controller/AuthController.java
  - src/main/java/com/.../service/AuthService.java
```

### 优先级2 (第2周): 虚拟养成系统
```
目标: 实现玩具状态管理
关键: 设计缓存策略优化性能
```

### 优先级3 (第3周): 情绪日记系统
```
目标: 用户日记记录和分析
```

### 优先级4 (待确认): 硬件蓝牙联动
```
关键: 需要确认蓝牙协议规范
```

---

## 🔄 Maven常用命令

```powershell
# 完整编译+运行
mvn clean spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"

# 跳过测试构建
mvn clean package -DskipTests

# 查看依赖树
mvn dependency:tree

# 清理Maven缓存
mvn clean

# 仅编译
mvn clean compile

# 运行所有测试
mvn test

# 生成项目文档
mvn site
```

---

## 💡 IDE 推荐配置

### IntelliJ IDEA
```
1. 导入: File → Open → pom.xml
2. SDK: File → Project Structure → Project SDK → 17
3. Maven: Maven → Profiles → dev
4. Run: Run → Edit Configurations → Maven → spring-boot:run
```

### Visual Studio Code
```
需要安装扩展:
- Extension Pack for Java
- Spring Boot Extension Pack
- Maven for Java

然后: F5 运行
```

---

## 📞 调试快速参考

### 启用完整调试日志
```powershell
mvn spring-boot:run \
  -Dspring-boot.run.arguments="--spring.profiles.active=dev --debug" \
  -Dlogging.level.root=DEBUG
```

### 查看数据库连接状态
应用启动日志中会输出：
```
HikariPool-1 - Starting...
HikariPool-1 - Start completed.
```

### 验证数据库表是否创建
```powershell
mysql -u root -p020805 constellation_emotion -e "SHOW TABLES;"
```

---

## ✨ 启动成功的标志

看到以下日志表示一切正常：

```
===============================================
  Tomcat started on port(s): 8082 (http)
===============================================
Started BusBookingSystemApplication in 12.345 seconds (process running for 15.678s)
===============================================

✅ 应用已启动！
📍 API 地址: http://localhost:8082/api
📚 查看日志了解详细信息
```

---

## 🎓 学习资源

- **Spring Boot 官方文档:** https://spring.io/projects/spring-boot
- **JWT认证:** https://jwt.io
- **MySQL文档:** https://dev.mysql.com/doc
- **JPA/Hibernate:** https://hibernate.org

---

## 📞 常见问题汇总

详细问题解决方案见: **ENGINEERING_CONFIG.md** (第八部分)

---

**准备好了吗?** 

👉 现在就按照 **QUICK_CONFIG.md** 中的步骤启动项目吧！

---

**文档版本:** 1.0  
**创建时间:** 2026-04-11  
**所有配置已预设，无需修改即可启动**
