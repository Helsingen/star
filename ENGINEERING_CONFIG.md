# 🔧 工程配置完整指南

## 一、项目信息速查

```
项目名称: Constellation Emotion Companion App (星座情绪陪伴APP)
项目描述: 情绪陪伴 + 星座文化 + 虚拟养成 + 智能硬件互动

┌─────────────────────────────────────┐
│     技术栈信息                      │
├─────────────────────────────────────┤
│ JDK版本:      17 (必须)             │
│ Spring Boot:  3.3.10                │
│ 数据库:       MySQL 8.x             │
│ 缓存:         Redis 7.x (可选)      │
│ 构建工具:     Maven 3.8.x+          │
│ 前端:         Flutter               │
│ API认证:      JWT (JJWT 0.12.6)     │
└─────────────────────────────────────┘
```

---

## 二、本地开发环境 3 步启动

### 👉 推荐: 一键启动脚本

```powershell
# 打开PowerShell，进入项目根目录
cd D:\workSpace\javaWorkSpace\star

# 运行启动脚本
.\start-dev.ps1
```

脚本会自动:
- ✅ 创建MySQL数据库
- ✅ 清理旧编译文件
- ✅ 下载Maven依赖
- ✅ 启动Spring Boot应用

---

### 手动分步启动

#### 步骤1: 创建数据库 (20秒)

```powershell
mysql -u root -p020805 -e "CREATE DATABASE IF NOT EXISTS constellation_emotion CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
```

**验证成功:**
```powershell
mysql -u root -p020805 -e "SHOW DATABASES;" | findstr constellation_emotion
```

#### 步骤2: 清理和编译 (1-2分钟)

```powershell
cd D:\workSpace\javaWorkSpace\star
mvn clean install -DskipTests
```

**关键输出:**
```
[INFO] BUILD SUCCESS
[INFO] Total time:  XX.XXXs
```

#### 步骤3: 启动应用 (30秒)

**方式A - Maven直接运行 (开发推荐)**
```powershell
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

**方式B - 运行JAR包**
```powershell
mvn package -DskipTests
java -jar target/emotion-companion-1.0.0-SNAPSHOT.jar --spring.profiles.active=dev
```

**验证启动成功:**
```
✅ Tomcat started on port(s): 8082 (http)
✅ Started BusBookingSystemApplication in X.XXX seconds
```

---

## 三、MySQL 数据库配置

### 3.1 数据库连接信息

```ini
# application-dev.properties 已预配置

数据库类型:    MySQL
主机:          localhost
端口:          3306
数据库名:      constellation_emotion
用户名:        root
密码:          020805
字符集:        utf8mb4
时区:          UTC
```

### 3.2 连接字符串详解

```
jdbc:mysql://localhost:3306/constellation_emotion?
  useSSL=false                    # 开发环境不使用SSL
  serverTimezone=UTC              # 时区设置
  allowPublicKeyRetrieval=true    # MySQL 8.x 必需
  characterEncoding=utf8mb4        # 支持emoji和多语言
```

### 3.3 验证数据库连接

```powershell
# 测试MySQL连接
mysql -u root -p020805 -h localhost constellation_emotion -e "SELECT 1;"

# 如果输出 "1" 说明连接成功
```

### 3.4 自动建表说明

Spring Boot启动时会自动:
```
1. 扫描Entity类
2. 根据@Table和@Column注解生成表
3. 执行 create-if-not-exists 操作
4. 更新表结构（add columns）
```

配置项：
```ini
spring.jpa.hibernate.ddl-auto=update  # 开发环境推荐
spring.jpa.show-sql=true              # 输出SQL语句
```

---

## 四、Redis 缓存配置 (可选)

### 4.1 是否需要安装Redis？

**建议:** ✅ 安装 (用于短信验证码和缓存)

### 4.2 安装Redis

**Windows方案1: 使用WSL2**
```powershell
wsl sudo apt-get install redis-server
wsl sudo service redis-server start
```

**Windows方案2: Docker**
```powershell
docker run -d -p 6379:6379 --name redis redis:7-alpine
```

**Windows方案3: 直接下载**
https://github.com/microsoftarchive/redis/releases

### 4.3 验证Redis

```powershell
redis-cli ping
# 输出: PONG (说明连接成功)
```

### 4.4 禁用Redis (如暂不使用)

编辑 `application-dev.properties` 注释掉Redis配置:
```ini
# spring.data.redis.host=localhost
# spring.data.redis.port=6379
```

---

## 五、环境变量和配置管理

### 5.1 三层配置体系

```
application.properties (基础配置)
        ↓
application-dev.properties (开发环境)
        ↓ 被激活的profile
application-prod.properties (生产环境)
```

### 5.2 如何切换环境

**开发环境 (默认)**
```bash
--spring.profiles.active=dev
```

**生产环境**
```bash
--spring.profiles.active=prod
```

### 5.3 生产环境配置说明

`application-prod.properties` 支持环境变量注入:

```ini
spring.datasource.url=${DB_URL:默认值}
spring.datasource.username=${DB_USERNAME:默认值}
spring.datasource.password=${DB_PASSWORD:默认值}
jwt.secret=${JWT_SECRET:默认值}
```

设置环境变量方式:
```powershell
# Windows
$env:DB_URL="jdbc:mysql://prod-db:3306/constellation_emotion"
$env:JWT_SECRET="strong-secret-key-xxx"

# 启动应用
java -jar app.jar --spring.profiles.active=prod
```

---

## 六、Maven 依赖说明

### 6.1 核心依赖版本

| 依赖 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.3.10 | Spring框架最新版本 |
| Spring Data JPA | 3.3.10 | ORM框架 |
| Spring Security | 3.3.10 | 安全框架 |
| MySQL Driver | 8.1.0 | MySQL驱动 |
| JJWT | 0.12.6 | JWT认证库 |
| Redis | (spring-boot-starter) | 缓存 |
| Lombok | 1.18.34 | 简化代码 |
| FastJSON2 | 2.0.52 | JSON解析 |

### 6.2 添加新依赖

例如添加Swagger API文档:

```xml
<!-- pom.xml 中的 <dependencies> 内添加 -->
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.0.2</version>
</dependency>
```

然后运行:
```powershell
mvn clean install -DskipTests
```

### 6.3 查看依赖树

```powershell
mvn dependency:tree
```

---

## 七、IDE 配置指南

### 7.1 IntelliJ IDEA

**项目导入:**
1. File → Open → 选择 `pom.xml`
2. 选择 "Open as Project"

**SDK设置:**
1. File → Project Structure → Project SDK
2. 选择 JDK 17

**Maven激活:**
1. Maven → Profiles → 勾选 `dev`

**Lombok注解处理器:**
1. Settings → Compiler → Annotation Processors
2. ✅ Enable annotation processing

**运行配置:**
1. Run → Edit Configurations
2. 新建 Maven 配置
3. Command line: `spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"`

### 7.2 Eclipse

**导入项目:**
1. File → Import → Existing Maven Projects
2. 选择项目根目录

**Java编译级别:**
1. Project → Properties → Java Compiler
2. 设置为 17

**Maven：**
1. Project → Maven → Update Project

---

## 八、常见启动问题排查

### ❌ 问题1: MySQL 连接失败

```
Access denied for user 'root'@'localhost'
```

**检查清单:**
- [ ] MySQL服务是否运行? (`mysql -u root -p020805 -e "SELECT 1;"`)
- [ ] 密码是否正确? (当前为 `020805`)
- [ ] 数据库是否存在? (`SHOW DATABASES;`)
- [ ] 防火墙是否阻止? (关闭3306端口防火墙)

**解决方案:**
```powershell
# 重置MySQL密码
mysql -u root -e "ALTER USER 'root'@'localhost' IDENTIFIED BY '020805';"

# 更新配置
# application-dev.properties
spring.datasource.password=020805
```

### ❌ 问题2: Redis 连接异常

```
org.springframework.data.redis.connection.RedisConnectionException
```

**解决方案:**
1. 安装Redis (`redis-cli` 命令验证)
2. 或注释掉 `application-dev.properties` 中的Redis配置

### ❌ 问题3: JDK 版本不兼容

```
Error: java.lang.UnsupportedClassVersionError
Unsupported major.minor version 61
```

**原因:** JDK版本低于17

**解决:**
```powershell
# 检查版本
java -version

# 升级到JDK17+
# https://www.oracle.com/java/technologies/downloads/#java17
```

### ❌ 问题4: 端口被占用

```
Address already in use: bind
```

**解决:**
```powershell
# 查找占用进程
netstat -ano | findstr :8082

# 修改端口，编辑 application-dev.properties
server.port=8083
```

### ❌ 问题5: Maven 依赖下载很慢

**原因:** 国内网络访问国外仓库慢

**解决: 配置阿里镜像**

编辑 `~/.m2/settings.xml`:
```xml
<mirrors>
  <mirror>
    <id>aliyun</id>
    <mirrorOf>central</mirrorOf>
    <url>https://maven.aliyun.com/repository/central</url>
  </mirror>
</mirrors>
```

然后重新运行：
```powershell
mvn clean install -DskipTests
```

---

## 九、启动后验证

### 9.1 应用是否正常运行？

```powershell
# 检查应用是否监听8082端口
netstat -ano | findstr :8082

# 应该输出类似：
# TCP    0.0.0.0:8082    0.0.0.0:0    LISTENING    12345
```

### 9.2 是否能访问API？

```powershell
# 使用curl测试（需要安装curl）
curl http://localhost:8082/api/

# 或使用PowerShell
Invoke-WebRequest -Uri http://localhost:8082/api/
```

### 9.3 数据库是否连接成功？

查看启动日志，应该看到：
```
HikariPool-1 - Starting...
HikariPool-1 - Start completed.
```

---

## 十、开发工作流

### 10.1 修改代码后重启

```powershell
# 按 Ctrl+C 停止应用

# 重新启动
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

或使用IDE的"热部署":
- IntelliJ IDEA: Build → Recompile 'XXX.java'
- Eclipse: Project → Build Project

### 10.2 查看详细SQL日志

已在 `application-dev.properties` 配置:
```ini
spring.jpa.show-sql=true
logging.level.org.hibernate.SQL=DEBUG
```

启动后会输出所有SQL语句。

### 10.3 调试模式

```powershell
mvn spring-boot:run \
  -Dspring-boot.run.arguments="--spring.profiles.active=dev --debug" \
  -Dspring-boot.run.jvmArguments="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=y,address=5005"
```

然后在IDE中设置端口5005的Remote Debug连接。

---

## 十一、推荐的下一步

### 第1步: 验证启动成功 (5分钟)
- [ ] 确认应用启动无错误
- [ ] 检查数据库表是否自动创建
- [ ] 测试一个简单的API

### 第2步: 开发核心功能 (优先级)
1. **用户认证系统** (最高优先级)
   - 注册接口
   - 登录接口
   - JWT验证拦截器

2. **玩具养成系统** (中等优先级)
   - 玩具Entity建模
   - 状态管理Service

3. **情绪日记系统** (低优先级)
   - 日记记录接口

### 第3步: 配置开发工具
- [ ] 安装Postman或Insomnia测试API
- [ ] 配置Git版本控制
- [ ] 设置IDE代码检查工具

---

## 十二: 快速命令速查表

```powershell
# 启动开发
mvn clean spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"

# 启动生产
java -jar target/emotion-companion-1.0.0-SNAPSHOT.jar --spring.profiles.active=prod

# 跳过测试构建
mvn clean package -DskipTests

# 仅编译不打包
mvn clean compile

# 清理Maven缓存
mvn clean

# 查看依赖冲突
mvn dependency:tree

# 更新依赖
mvn versions:display-dependency-updates

# 运行测试
mvn test

# 检查代码风格
mvn checkstyle:check

# 查看项目信息
mvn project-info-reports:dependencies
```

---

## 总结

| 步骤 | 命令 | 预期耗时 |
|------|------|---------|
| 1. 创建数据库 | `mysql ... -e "CREATE DATABASE..."` | 20秒 |
| 2. 清理并构建 | `mvn clean install -DskipTests` | 1-2分钟 |
| 3. 启动应用 | `mvn spring-boot:run ...` | 30秒 |
| **总计** | - | **3-5分钟** |

🎉 **启动成功后:** 应用运行在 http://localhost:8082/api

---

**文档版本:** 1.0  
**更新时间:** 2026-04-11  
**维护者:** Architecture Team

