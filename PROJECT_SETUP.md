# 🚀 星座情绪陪伴 APP - 本地配置指南

## 一、项目信息速览

| 项目名称 | 星座情绪陪伴APP (Constellation Emotion Companion) |
|---------|------------------------------------------------|
| **JDK版本** | **17** (Spring Boot 3.3.10 requirement) |
| **数据库** | MySQL 8.x (本地开发推荐) |
| **缓存** | Redis (可选，用于短信验证码和缓存) |
| **后端框架** | Spring Boot 3.3.10 + Spring Data JPA |
| **认证方案** | JWT (JJWT 0.12.6) |
| **前端** | Flutter (跨平台) |
| **构建工具** | Maven 3.8.x |

---

## 二、本地开发环境配置

### 前置要求检查清单

- ✅ **JDK 17+** 已安装
- ✅ **Maven 3.8.x+** 已安装  
- ✅ **MySQL 8.x+** 已安装并运行
- ✅ **Redis 7.x+** (可选，但强烈建议装上)

### 2.1 验证环境

```powershell
# 检查JDK版本
java -version

# 检查Maven版本
mvn -version

# 检查MySQL连接
mysql -u root -p -e "SELECT VERSION();"

# 检查Redis连接
redis-cli ping
```

---

## 三、MySQL 本地数据库配置

### 3.1 创建数据库

```sql
-- 创建数据库
CREATE DATABASE constellation_emotion 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- 查看创建结果
SHOW DATABASES LIKE 'constellation_emotion';
```

### 3.2 验证MySQL驱动和配置

你的 `application-dev.properties` 已正确配置：
- ✅ 数据库URL: `jdbc:mysql://localhost:3306/constellation_emotion`
- ✅ 用户名: `root`
- ✅ 驱动: `com.mysql.cj.jdbc.Driver` (MySQL 8.x+)
- ✅ 字符编码: `utf8mb4` (支持emoji和多语言)

### 3.3 启用Hibernate DDL自动更新

配置中已包含：
```ini
spring.jpa.hibernate.ddl-auto=update
```
这会自动创建/更新表结构（开发环境推荐）

---

## 四、项目初始化步骤

### 4.1 克隆/打开项目

```powershell
cd D:\workSpace\javaWorkSpace\star
```

### 4.2 清理旧编译文件

```powershell
mvn clean
```

### 4.3 下载依赖并构建

```powershell
mvn install -DskipTests
```

### 4.4 启动应用

#### 方式一：使用Maven运行

```powershell
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

#### 方式二：编译后运行JAR

```powershell
mvn package -DskipTests
java -jar target/emotion-companion-1.0.0-SNAPSHOT.jar --spring.profiles.active=dev
```

#### 方式三：使用IDE启动脚本

Windows已提供：
```powershell
.\start-dev.ps1
```

### 4.5 验证启动成功

```
✅ 看到以下日志表示成功启动：
  - "Tomcat started on port(s): 8082"
  - "Started BusBookingSystemApplication"
```

访问API文档：
- http://localhost:8082/api/health (需自行创建health endpoint)
- http://localhost:8082/api/swagger-ui.html (需添加Swagger依赖)

---

## 五、配置文件说明

### 5.1 profile激活机制

项目支持多个配置文件：
- `application.properties` - 公共配置
- `application-dev.properties` - 开发环境配置
- `application-prod.properties` - 生产环境配置

**激活方式：**

```bash
# 开发环境（默认）
--spring.profiles.active=dev

# 生产环境
--spring.profiles.active=prod
```

### 5.2 关键配置参数

| 配置项 | 当前值 | 说明 |
|--------|------|------|
| `server.port` | 8082 | API服务端口 |
| `server.servlet.context-path` | /api | API根路径 |
| `spring.jpa.hibernate.ddl-auto` | update | 自动更新表结构 |
| `jwt.expiration` | 86400000 | JWT过期时间（24小时） |
| `spring.data.redis.host` | localhost | Redis主机 |
| `file.upload.max-size` | 10MB | 文件上传大小限制 |

---

## 六、Redis 缓存配置（可选但推荐）

### 6.1 安装Redis

**Windows:**
```powershell
# 如果使用Chocolatey
choco install redis

# 或使用WSL2中的Redis
wsl sudo service redis-server start
```

**Docker方式:**
```powershell
docker run -d -p 6379:6379 --name redis redis:7-alpine
```

### 6.2 验证Redis

```powershell
redis-cli ping
# 输出: PONG
```

### 6.3 禁用Redis（如暂不使用）

在 `application-dev.properties` 中注释Redis配置：
```ini
# spring.data.redis.host=localhost
# spring.data.redis.port=6379
```

---

## 七、IDE 配置建议

### 7.1 IntelliJ IDEA

1. **设置JDK 17:**
   - File → Project Structure → Project SDK → 17
   
2. **激活Maven Profile:**
   - Maven → Profiles → 勾选 `dev`

3. **启用注解处理器（Lombok）:**
   - Settings → Compiler → Annotation Processors → Enable annotation processing

### 7.2 Eclipse

1. **Java Compliance Level:** 17
2. **M2E Maven配置:** 自动下载source和javadoc

---

## 八、首次启动可能的问题排查

### 问题1：MySQL连接失败
```
Error: Access denied for user 'root'@'localhost'
```
**解决方案：**
- 确认MySQL服务正在运行
- 修改 `application-dev.properties` 中的密码
- 检查 `useSSL=false&allowPublicKeyRetrieval=true`

### 问题2：RedisConnectionException
```
Cannot get a connection, pool error
```
**解决方案：**
- 启动Redis服务
- 或在 `application-dev.properties` 中注释Redis配置

### 问题3：Unsupported major.minor version 61
```
Error: java.lang.UnsupportedClassVersionError
```
**解决方案：**
- 确认使用JDK 17+（major version = 61）
- 不支持Java 11或以下版本

### 问题4：端口8082被占用
```
Address already in use: bind
```
**解决方案：**
```powershell
# 查找占用进程
netstat -ano | findstr :8082

# 修改端口
# server.port=8083
```

---

## 九、技术架构概览

```
┌─────────────────────────────────────────────────────┐
│                   Flutter APP                        │
│           (Android / iOS / Web)                      │
└──────────────────┬──────────────────────────────────┘
                   │ HTTP/HTTPS
                   ▼
┌─────────────────────────────────────────────────────┐
│            Spring Boot 3.3.10 API                    │
│  ├─ Controller Layer (RESTful endpoints)            │
│  ├─ Service Layer (业务逻辑)                        │
│  ├─ Repository Layer (JPA)                          │
│  ├─ Security (JWT认证)                              │
│  └─ Config (Configuration classes)                  │
└──────────────────┬──────────────────────────────────┘
                   │
        ┌──────────┴──────────┐
        ▼                     ▼
   ┌─────────┐          ┌──────────┐
   │ MySQL   │          │  Redis   │
   │  8.x    │          │  7.x+    │
   └─────────┘          └──────────┘
```

---

## 十、开发工作流

### 10.1 新功能开发流程

1. **创建Feature分支**
   ```bash
   git checkout -b feature/auth-system
   ```

2. **开发Entity和Repository**
   ```
   src/main/java/com/constellation/entity/User.java
   src/main/java/com/constellation/repository/UserRepository.java
   ```

3. **开发Service业务逻辑**
   ```
   src/main/java/com/constellation/service/UserService.java
   ```

4. **开发Controller API**
   ```
   src/main/java/com/constellation/controller/UserController.java
   ```

5. **编写单元测试**
   ```
   src/test/java/com/constellation/service/UserServiceTest.java
   ```

6. **提交并测试**

### 10.2 调试技巧

```bash
# 启用详细日志调试
mvn spring-boot:run -Dlogging.level.root=DEBUG

# 查看SQL执行语句
# 已在application-dev.properties配置：
# spring.jpa.show-sql=true
# logging.level.org.hibernate.SQL=DEBUG
```

---

## 十一、下一步行动计划

### 第1阶段：核心认证系统（1-2周）
- ✅ JPA Entity设计（m_user, t_user_auth, t_sms_code）
- ✅ 注册/登录接口
- ✅ JWT工具类和拦截器
- ✅ 短信验证码集成
- ✅ 单元测试

### 第2阶段：玩具养成系统（2-3周）
- 玩具状态Entity建模
- 养成规则Service实现
- 状态更新接口
- Redis缓存优化

### 第3阶段：情绪日记系统（1-2周）
- 日记Entity设计
- 日记CRUD接口
- 周报分析算法

### 第4阶段：星座系统（1周）
- 星座数据Entity
- 星座运势接口
- UI主题切换接口

### 第5阶段：硬件联调（待确认）
- 蓝牙协议设计
- 设备通信接口
- WebSocket实时交互

---

## 十二、常用命令速查表

```powershell
# 启动开发服务
mvn clean spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"

# 构建项目
mvn clean package -DskipTests

# 运行测试
mvn test

# 查看依赖树
mvn dependency:tree

# 格式化代码
mvn spotless:apply

# 清理Maven缓存
mvn clean

# 跳过测试打包
mvn package -DskipTests=true

# 指定输出JAR名称
mvn package -DfinalName=constellation-app
```

---

## 十三、联系和支持

- 📚 **项目文档:** `/ARCHITECTURE_GUIDE.md`
- 🔧 **技术决策:** `/TECHNICAL_DECISIONS.md`  
- 📊 **项目状态:** `/PROJECT_STATUS.md`
- 🎯 **快速开始:** `/QUICK_START.md`

---

**最后更新:** 2026-04-11  
**维护者:** Architecture Team  
**版本:** 1.0.0-SNAPSHOT
