# 星座情绪陪伴APP - 项目本地配置指南

## 📋 项目基本信息

| 项目 | 值 |
|------|-----|
| **项目名称** | Constellation Emotion Companion App |
| **JDK版本** | **Java 17** |
| **Spring Boot版本** | 3.3.10 |
| **数据库** | MySQL 8.0+ |
| **缓存** | Redis (可选) |
| **构建工具** | Maven |

---

## 🚀 快速启动（5分钟）

### 1️⃣ 前置要求

```bash
# 检查 Java 17
java -version
# 输出应显示: openjdk version "17" 或更高

# 检查 Maven
mvn -version
# 输出应显示 Maven 3.6.0+ 和 Java 17

# 检查 MySQL
mysql --version
# 输出应显示 MySQL 8.0+
```

### 2️⃣ 数据库初始化

#### 方式A: 使用SQL脚本（推荐）

```bash
# 进入MySQL
mysql -u root -p

# 执行初始化脚本
source src/main/resources/init-db.sql;

# 验证
USE constellation_emotion;
SHOW TABLES;
```

#### 方式B: 手动操作

```sql
-- 1. 创建数据库
CREATE DATABASE constellation_emotion 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- 2. 使用数据库
USE constellation_emotion;

-- 3. 复制 init-db.sql 中的所有 CREATE TABLE 语句
-- 4. 逐条执行
```

### 3️⃣ 启动应用

```bash
# 方式A: Maven 命令
cd D:\workSpace\javaWorkSpace\star
mvn clean install
mvn spring-boot:run

# 方式B: 使用 IDE 直接运行
# 在 JetBrains IDEA 中：
# 1. 右键点击 BusBookingSystemApplication.java（需更名为 ConstellationEmotion...）
# 2. 选择 "Run 'ApplicationClass.main()'"

# 方式C: 编译后运行 JAR
mvn clean package
java -jar target/emotion-companion-1.0.0-SNAPSHOT.jar --spring.profiles.active=dev
```

### 4️⃣ 验证启动

访问以下端点：

```bash
# API 基础路径
http://localhost:8082/api

# 健康检查（如已配置）
http://localhost:8082/api/actuator/health

# 预期返回 404 或 health 信息表示服务正常运行
```

---

## 📊 环境配置说明

### 开发环境配置 (`application-dev.properties`)

```properties
# 数据库
spring.datasource.url=jdbc:mysql://localhost:3306/constellation_emotion?...
spring.datasource.username=root
spring.datasource.password=root

# Redis（本地默认）
spring.data.redis.host=localhost
spring.data.redis.port=6379

# 服务端口
server.port=8082

# JWT 密钥（开发用，勿用于生产）
jwt.secret=constellation-emotion-secret-key-2024-...
```

### 切换环境激活方式

#### 方式1: 命令行激活
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

#### 方式2: application.properties 指定
```properties
spring.profiles.active=dev
```

#### 方式3: IDE 运行配置
- JetBrains IDEA: 
  - Run → Edit Configurations
  - 在 "VM options" 填入: `-Dspring.profiles.active=dev`
  - 或在 "Environment variables" 填入: `SPRING_PROFILES_ACTIVE=dev`

#### 方式4: 系统环境变量
```bash
# PowerShell
$env:SPRING_PROFILES_ACTIVE = "dev"

# 命令提示符
set SPRING_PROFILES_ACTIVE=dev
```

---

## 🔧 常见问题排查

### ❌ 问题1: 连接 MySQL 失败

**错误信息示例**
```
Access denied for user 'root'@'localhost'
```

**解决方案**
1. 确认 MySQL 正在运行
   ```bash
   # Windows
   net start MySQL80  # 根据版本调整
   
   # 或在任务管理器中查看 "MySQL80" 服务
   ```

2. 验证数据库连接
   ```bash
   mysql -u root -p
   # 输入密码（通常是 root）
   ```

3. 修改 `application-dev.properties`
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/constellation_emotion?useSSL=false&serverTimezone=UTC&characterEncoding=utf8mb4
   spring.datasource.username=root
   spring.datasource.password=YOUR_MYSQL_PASSWORD  # 改为你的密码
   ```

### ❌ 问题2: 端口 8082 已被占用

**错误信息示例**
```
Address already in use: bind
```

**解决方案**
```bash
# 方案A: 查找占用端口的进程
netstat -ano | findstr :8082

# 方案B: 修改端口
# 在 application-dev.properties 中：
server.port=8083  # 改为其他端口
```

### ❌ 问题3: Redis 连接失败（可选）

如果你还没有 Redis，可以：

**方案A: 禁用 Redis**
```properties
# 在 application-dev.properties 中注释掉或移除 Redis 配置
# spring.data.redis.host=localhost
# spring.data.redis.port=6379
```

**方案B: 安装 Redis**
- 下载: https://github.com/microsoftarchive/redis/releases
- 安装后启动: `redis-server`

### ❌ 问题4: Maven 依赖下载失败

**解决方案**
```bash
# 清除本地缓存
mvn clean install -U

# 或配置国内镜像 (settings.xml)
# 添加阿里云镜像源
```

### ❌ 问题5: JDK 版本不匹配

**错误信息示例**
```
[ERROR] COMPILATION ERROR : [ERROR] Unable to parse the command line options: [unrecognized option: --release 17]
```

**解决方案**
```bash
# 检查 JAVA_HOME 环境变量
echo %JAVA_HOME%

# 应该指向 JDK 17 目录，例如：
# C:\Program Files\Java\jdk-17

# 重新配置后重启 IDE/终端
```

---

## 📦 本地 MySQL 配置快速参考

### Windows 上的 MySQL 安装

1. 下载: https://dev.mysql.com/downloads/mysql/
2. 安装向导中选择：
   - ✅ MySQL Server
   - ✅ MySQL Workbench（可视化工具）
3. 配置端口: `3306`（默认）
4. 设置 root 密码: `root`（或你的密码）

### 验证 MySQL 连接

```bash
mysql -u root -p
# 输入密码

# 创建测试数据库
CREATE DATABASE test;
USE test;
SHOW TABLES;  # 应返回空结果
```

---

## 🎯 项目架构快速预览

```
星座情绪陪伴APP
├── 用户系统（用户注册/登录/JWT认证）
├── 玩具养成系统（虚拟宠物成长）
├── 情绪日记系统（每日情绪记录）
├── 星座系统（12星座 + 运势）
├── 支付系统（虚拟货币充值）
└── 硬件交互系统（蓝牙设备联动）

技术栈:
├── 后端: Java 17 + Spring Boot 3.3.10
├── 数据库: MySQL 8.0 + Redis (可选)
├── 认证: JWT (JJWT)
├── 构建: Maven
└── 前端: Flutter (独立项目)
```

---

## 📱 API 基本调用

启动后，使用 Postman 测试 API：

```bash
# 基础URL
http://localhost:8082/api

# 示例端点（待实现）
POST   /api/auth/register          # 注册
POST   /api/auth/login              # 登录
GET    /api/user/profile            # 获取用户信息
GET    /api/constellation/list      # 获取星座列表
```

---

## 🔐 环境变量配置（生产环境）

创建 `.env` 文件或使用系统环境变量：

```bash
# 数据库
DB_URL=jdbc:mysql://mysql-server:3306/constellation_emotion
DB_USERNAME=db_user
DB_PASSWORD=db_password

# Redis
REDIS_HOST=redis-server
REDIS_PORT=6379

# JWT
JWT_SECRET=your-secure-secret-key-change-in-production

# 应用
PORT=8080
```

---

## ✅ 启动检查清单

- [ ] Java 17 已安装
- [ ] MySQL 8.0+ 已安装并运行
- [ ] Maven 已安装
- [ ] 数据库 `constellation_emotion` 已创建
- [ ] `application-dev.properties` 中数据库密码已更新
- [ ] 未被其他应用占用端口 8082
- [ ] IDE 已正确配置 JDK 17

---

## 📞 技术支持

如遇问题，查看：
1. `application-dev.properties` 中的日志配置
2. 控制台输出的错误堆栈
3. `src/main/resources/init-db.sql` 中的数据库设计文档

---

**祝你编码愉快！** 🚀
