# 快速配置指南 (3分钟快速启动)

## 🚀 最快方式启动

### 1️⃣ 前置环境检查 (30秒)

```powershell
# 验证Java版本是否为17+
java -version

# 验证MySQL运行
mysql -u root -p020805 -e "SELECT 1;"

# 可选：验证Redis运行（如安装了）
redis-cli ping
```

### 2️⃣ 创建数据库 (30秒)

```powershell
# 打开MySQL客户端
mysql -u root -p020805

# 在MySQL命令行中执行
CREATE DATABASE IF NOT EXISTS constellation_emotion 
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

EXIT;
```

或一行命令：
```powershell
mysql -u root -p020805 -e "CREATE DATABASE IF NOT EXISTS constellation_emotion CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
```

### 3️⃣ 清理并构建项目 (1-2分钟)

```powershell
cd D:\workSpace\javaWorkSpace\star

# 清理旧文件
mvn clean

# 下载依赖并编译
mvn install -DskipTests
```

### 4️⃣ 启动应用 (30秒)

#### 方式A：用Maven直接运行（推荐开发用）
```powershell
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

#### 方式B：编译后运行JAR
```powershell
mvn package -DskipTests
java -jar target/emotion-companion-1.0.0-SNAPSHOT.jar --spring.profiles.active=dev
```

#### 方式C：使用PowerShell启动脚本
```powershell
.\start-dev.ps1
```

### 5️⃣ 验证启动成功 ✅

看到以下日志说明启动成功：
```
Tomcat started on port(s): 8082 (http) with context path '/api'
Started BusBookingSystemApplication in X.XXX seconds
```

---

## 📝 配置说明

| 配置项 | 值 | 说明 |
|--------|-----|------|
| JDK | 17 | **必须**, Spring Boot 3.3.10要求 |
| MySQL | 本地 | DB名: `constellation_emotion`, 用户: `root`, 密码: `020805` |
| Redis | 本地可选 | 用于验证码和缓存，不装也能运行 |
| 端口 | 8082 | API服务端口 |
| API前缀 | /api | 所有接口加上 `/api` 前缀 |

---

## ⚠️ 常见问题

### Q: 提示 "Access denied for user 'root'@'localhost'"
**A:** MySQL密码错误，检查 `application-dev.properties`:
```ini
spring.datasource.password=020805
```

### Q: 提示 "Cannot connect to Redis"
**A:** 这是可选的，注释掉 `application-dev.properties` 中的Redis配置即可

### Q: 提示 "Unsupported major.minor version 61"
**A:** JDK版本太低，需要JDK 17+

### Q: 端口 8082 被占用
**A:** 修改 `application-dev.properties`:
```ini
server.port=8083
```

### Q: 启动卡在依赖下载
**A:** Maven国内镜像配置，编辑 `~/.m2/settings.xml`:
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

## 📊 项目结构

```
star/
├── src/main/java/com/busbooking/bus_booking_system/
│   ├── BusBookingSystemApplication.java      # 启动类
│   ├── controller/                            # API端点
│   ├── service/                               # 业务逻辑
│   ├── entity/                                # JPA实体
│   ├── repository/                            # 数据访问层
│   ├── security/                              # JWT认证
│   └── config/                                # 配置类
├── src/main/resources/
│   ├── application.properties                 # 公共配置
│   ├── application-dev.properties             # 开发配置 ⭐
│   ├── application-prod.properties            # 生产配置
│   └── init-db.sql                            # 数据库初始化
├── pom.xml                                    # Maven配置
└── README.md                                  # 项目说明
```

---

## 🔄 后续步骤

启动成功后，接下来可以：

1. **开发登录认证模块** (推荐首先开发)
   - `src/main/java/com/constellation/controller/AuthController.java`
   - `src/main/java/com/constellation/service/AuthService.java`

2. **配置Swagger API文档** (可视化API测试)
   ```xml
   <!-- 在pom.xml添加 -->
   <dependency>
       <groupId>org.springdoc</groupId>
       <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
       <version>2.0.2</version>
   </dependency>
   ```

3. **创建测试数据** (方便调试)
   ```sql
   INSERT INTO m_user (uid, mobile, nickname) 
   VALUES ('uid_001', '13800138000', '测试用户');
   ```

---

## 💡 开发技巧

### 快速重启（修改代码后）
```powershell
# 按 Ctrl+C 停止服务
# 然后重新运行：
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

### 查看SQL执行
已在 `application-dev.properties` 配置，启动后能看到：
```ini
spring.jpa.show-sql=true
```

### 调试模式启动
```powershell
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev --debug"
```

---

**预计总耗时:** 3-5分钟 (取决于网络速度和依赖下载)

**遇到问题?** 查看 `PROJECT_SETUP.md` 获得详细说明
