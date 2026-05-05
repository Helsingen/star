# 星座情绪陪伴APP - 项目配置完成指南

## 项目信息

- **项目名称**: Constellation Emotion Companion App (星座情绪陪伴APP)
- **版本**: 1.0.0-SNAPSHOT
- **Java版本**: JDK 17
- **Spring Boot版本**: 3.3.10
- **构建工具**: Maven

## 当前项目状态

✅ **编译成功** - 所有源代码已成功编译

### 核心组件

#### 1. 用户认证系统
- **AuthService**: 手机号+短信验证码认证
- **UserService**: 用户信息管理
- **AuthController**: 认证API端点
- **支持功能**:
  - 请求注册验证码
  - 请求登录验证码
  - 用户注册（自动登录）
  - 用户登录
  - JWT Token生成

#### 2. 虚拟玩具养成系统
- **UserPetService**: 虚拟玩具管理
- **功能**:
  - 创建初始玩具
  - 喂食（增加能量和心情值）
  - 抚摸（增加心情值）
  - 获取玩具状态
  - 等级提升
  - 玩具重命名

#### 3. 情绪日记系统
- **EmotionDiaryService**: 情绪记录和分析
- **功能**:
  - 创建日记
  - 更新日记
  - 删除日记
  - 分页查询
  - 按日期范围查询
  - 月度报告（平均心情、心情分布等）

#### 4. 星座系统
- **ConstellationService**: 星座信息和运势
- **功能**:
  - 获取所有星座信息
  - 根据名称查询星座
  - 根据日期查询星座
  - 获取每日运势（模拟实现）
  - 管理星座信息

## 数据库配置

### MySQL配置

```properties
# 连接信息
spring.datasource.url=jdbc:mysql://localhost:3306/constellation_emotion?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&characterEncoding=utf8mb4&useUnicode=true
spring.datasource.username=root
spring.datasource.password=020805
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# 重要: 使用 utf8mb4 编码而不是 utf8
```

### 必要的数据库表

核心表结构：
1. **m_user** - 用户主表
2. **t_user_auth** - 用户认证表
3. **t_sms_code** - 短信验证码表
4. **t_login_log** - 登录日志表
5. **t_user_pet** - 虚拟玩具表
6. **t_emotion_diary** - 情绪日记表
7. **t_constellation** - 星座信息表

### 数据库初始化

执行 `src/main/resources/init-db.sql` 来创建所有必要的表。

## Redis配置（可选）

```properties
spring.data.redis.host=localhost
spring.data.redis.port=6379
spring.data.redis.password=
spring.data.redis.database=0
spring.data.redis.timeout=60000
spring.redis.jedis.pool.max-active=8
spring.redis.jedis.pool.max-idle=8
spring.redis.jedis.pool.min-idle=0
```

## JWT配置

需要在 `application-dev.properties` 中添加：

```properties
jwt.secret=your-secret-key-must-be-at-least-32-characters-long-for-security
jwt.expiration=18000000
```

## 服务器配置

```properties
server.port=8082
server.servlet.context-path=/api
server.error.include-message=always
server.error.include-stacktrace=on_param
```

## API 端点总览

### 认证相关
- `POST /api/auth/request-register-code` - 请求注册验证码
- `POST /api/auth/request-login-code` - 请求登录验证码
- `POST /api/auth/register` - 注册用户
- `POST /api/auth/login` - 登录用户
- `POST /api/auth/logout` - 登出

### 用户相关
- `GET /api/users/{userId}` - 获取用户信息
- `GET /api/users/profile/{userId}` - 获取用户资料
- `PUT /api/users/{userId}` - 更新用户信息
- `PUT /api/users/{userId}/avatar` - 更新头像
- `GET /api/users/check/{mobile}` - 检查用户是否存在

### 虚拟玩具（待实现）
- `POST /api/pets` - 创建玩具
- `GET /api/pets/{userId}` - 获取玩具信息
- `POST /api/pets/{petId}/feed` - 喂食
- `POST /api/pets/{petId}/stroke` - 抚摸
- `GET /api/pets/{petId}/status` - 获取状态

### 情绪日记（待实现）
- `POST /api/diaries` - 创建日记
- `PUT /api/diaries/{diaryId}` - 更新日记
- `DELETE /api/diaries/{diaryId}` - 删除日记
- `GET /api/diaries/user/{userId}` - 获取用户日记
- `GET /api/diaries/user/{userId}/monthly-report` - 月度报告

### 星座相关（待实现）
- `GET /api/constellations` - 获取所有星座
- `GET /api/constellations/{name}` - 获取星座信息
- `GET /api/constellations/{name}/fortune` - 获取运势

## 启动项目

### 开发环境启动

1. **确保MySQL运行**
   ```powershell
   # 检查MySQL状态
   ```

2. **编译和启动**
   ```powershell
   $env:JAVA_HOME='C:\Users\Administrator\.jdks\jbr-17.0.14'
   $env:Path = "$env:JAVA_HOME\bin;" + $env:Path
   cd D:\workSpace\javaWorkSpace\star
   .\mvnw.cmd spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
   ```

3. **或者使用打包方式**
   ```powershell
   .\mvnw.cmd clean package -DskipTests
   java -jar target/emotion-companion-1.0.0-SNAPSHOT.jar --spring.profiles.active=dev
   ```

4. **访问应用**
   - API主地址: `http://localhost:8082/api`
   - 测试注册: `POST http://localhost:8082/api/auth/request-register-code`

## 已移除的功能

以下Bus预订系统相关功能已完全移除：
- ❌ Bus管理系统
- ❌ 班车预订功能
- ❌ 乘客管理
- ❌ 座位预订

## 下一步任务

### 需要实现的功能
1. ✏️ 完整的虚拟玩具API控制器
2. ✏️ 情绪日记API控制器
3. ✏️ 星座API控制器
4. ✏️ 蓝牙硬件交互接口
5. ✏️ SMS短信服务集成
6. ✏️ 支付系统集成
7. ✏️ 前端集成（Flutter/React）

### 需要优化的地方
1. 🔧 添加@Builder.Default注解修复Lombok警告
2. 🔧 更新JwtUtil以使用新的JJWT API
3. 🔧 增强错误处理和验证
4. 🔧 添加单元测试和集成测试
5. 🔧 性能优化和缓存策略

## 关键文件位置

- **主程序**: `src/main/java/com/busbooking/bus_booking_system/BusBookingSystemApplication.java`
- **数据库配置**: `src/main/resources/application-dev.properties`
- **数据库初始化**: `src/main/resources/init-db.sql`
- **实体类**: `src/main/java/com/busbooking/bus_booking_system/entity/`
- **服务层**: `src/main/java/com/busbooking/bus_booking_system/service/`
- **控制器**: `src/main/java/com/busbooking/bus_booking_system/controller/`
- **数据访问**: `src/main/java/com/busbooking/bus_booking_system/repository/`

## 技术栈总结

| 组件 | 版本/技术 | 说明 |
|------|---------|------|
| Java | 17 | LTS版本 |
| Spring Boot | 3.3.10 | 最新稳定版 |
| Spring Data JPA | 3.3.10 | ORM框架 |
| Spring Security | 6.3.8 | 安全框架 |
| MySQL | 8.x | 数据库 |
| Redis | 可选 | 缓存和消息队列 |
| JWT (JJWT) | 0.12.6 | 令牌认证 |
| Lombok | 1.18.34 | 代码生成 |
| Hibernate | 6.5.3.Final | JPA实现 |

## 联系与支持

如有问题，请参考以下资源：
- Spring Boot 官方文档: https://spring.io/projects/spring-boot
- MySQL 官方文档: https://dev.mysql.com/doc/
- JJWT 文档: https://github.com/jwtk/jjwt

---

**项目配置完成时间**: 2026-04-11
**状态**: ✅ 编译成功，可进入开发阶段
