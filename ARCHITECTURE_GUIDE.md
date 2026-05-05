# 星座情绪陪伴APP - 工程改进方案

## 📋 当前项目分析

### ✅ 已完成的工作

| 组件 | 状态 | 备注 |
|------|------|------|
| **项目标识** | ✅ | 已更新为 `emotion-companion` |
| **JDK 版本** | ✅ | Java 17 (最新 LTS) |
| **框架版本** | ✅ | Spring Boot 3.3.10 (最新稳定) |
| **数据库支持** | ✅ | MySQL 8.0+ + MySQL Connector 8.1.0 |
| **JWT 认证** | ✅ | JJWT 0.12.6 已配置 |
| **Redis 支持** | ✅ | spring-boot-starter-data-redis 已加入 |
| **本地环境配置** | ✅ | application-dev.properties 已创建 |
| **生产环境配置** | ✅ | application-prod.properties 已创建 |
| **数据库设计** | ✅ | init-db.sql 完整设计（含所有表结构） |

---

## 🎯 改进建议

### 第一优先级（立即执行）

#### 1. 项目重命名（包路径更新）

当前项目包路径仍然是 `com.busbooking`，需要更新为 `com.constellation`：

```bash
# 步骤1: 创建新的包结构
src/main/java/com/constellation/emotion_companion/
├── ConstellationEmotion CompanionApplication.java  # 重命名主类
├── controller/
│   ├── AuthController.java
│   ├── UserController.java
│   ├── PetController.java
│   ├── DiaryController.java
│   └── ConstellationController.java
├── entity/
│   ├── User.java
│   ├── UserAuth.java
│   ├── Pet.java
│   ├── Diary.java
│   ├── Constellation.java
│   └── ...
├── repository/
│   ├── UserRepository.java
│   ├── PetRepository.java
│   └── ...
├── service/
│   ├── AuthService.java
│   ├── UserService.java
│   ├── PetService.java
│   └── ...
├── security/
│   ├── JwtProvider.java
│   ├── JwtAuthenticationFilter.java
│   └── SecurityConfig.java
├── config/
│   ├── RedisConfig.java
│   ├── WebConfig.java
│   └── ...
├── dto/
│   ├── LoginRequest.java
│   ├── RegisterRequest.java
│   ├── UserResponse.java
│   └── ...
├── exception/
│   ├── BusinessException.java
│   ├── GlobalExceptionHandler.java
│   └── ...
├── util/
│   ├── JwtUtil.java
│   ├── DateUtil.java
│   └── ...
└── constant/
    ├── Constants.java
    ├── ErrorCode.java
    └── ...
```

#### 2. 核心工具类实现

需要实现的关键类：

```java
// 1. JWT 工具类
com/constellation/emotion_companion/util/JwtUtil.java
- 生成Token
- 验证Token
- 提取用户信息

// 2. 响应统一格式
com/constellation/emotion_companion/dto/ResponseResult.java
- 成功响应
- 错误响应
- 统一状态码

// 3. 全局异常处理
com/constellation/emotion_companion/exception/GlobalExceptionHandler.java
- 参数验证异常
- 业务异常
- 系统异常

// 4. Security 配置
com/constellation/emotion_companion/security/JwtAuthenticationFilter.java
- JWT 拦截器
- token 验证
- 用户上下文设置
```

#### 3. 实现认证体系（核心）

按以下顺序实现：

```
1. UserService（用户服务）
   └─ 用户创建、查询、更新

2. AuthService（认证服务）
   ├─ 注册流程
   ├─ 登录流程
   ├─ 验证码生成/验证
   └─ Token 生成

3. AuthController（认证接口）
   ├─ POST /api/auth/register
   ├─ POST /api/auth/login
   ├─ POST /api/auth/send-sms
   └─ POST /api/auth/verify-sms

4. JwtAuthenticationFilter（JWT过滤器）
   └─ 请求拦截+验证
```

---

### 第二优先级（一周内）

#### 1. 玩具养成系统

```java
// 实现顺序
PetService.java
  ├─ createPet(userId, petType)
  ├─ getPetInfo(petId)
  ├─ feedPet(petId)
  ├─ strokePet(petId)
  └─ levelUp(petId)

PetController.java
  ├─ GET /api/pet/{id}
  ├─ POST /api/pet
  ├─ PUT /api/pet/{id}/feed
  ├─ PUT /api/pet/{id}/stroke
  └─ PUT /api/pet/{id}/levelup

PetInteractionService.java（记录互动日志）
```

#### 2. 情绪日记系统

```java
DiaryService.java
  ├─ createDiary(userId, content, tags)
  ├─ getDiaryByDate(userId, date)
  ├─ getWeeklyReport(userId)
  └─ deleteDiary(diaryId)

DiaryController.java
  ├─ POST /api/diary
  ├─ GET /api/diary/date/{date}
  ├─ GET /api/diary/weekly
  └─ DELETE /api/diary/{id}
```

#### 3. 星座系统

```java
ConstellationService.java
  ├─ getAllConstellations()
  ├─ getFortuneByDate(constellationId, date)
  └─ getFortuneRange(constellationId, startDate, endDate)

ConstellationController.java
  ├─ GET /api/constellation
  ├─ GET /api/constellation/{id}/fortune
  └─ GET /api/constellation/{id}/fortune/range
```

---

### 第三优先级（关键但依赖）

#### 1. 支付系统

需要确认：
- 第三方支付接口（支付宝/微信/Apple Pay）
- 虚拟货币规则
- 充值档位

#### 2. 蓝牙硬件交互

需要获取：
- 蓝牙协议文档
- 固件通信格式
- 支持的命令列表

---

## 📁 改进后的项目结构

```
star/
├── pom.xml (✅ 已更新)
├── LOCAL_SETUP_GUIDE.md (✅ 已创建)
├── ARCHITECTURE_GUIDE.md (本文档)
│
├── src/main/
│   ├── java/com/constellation/emotion_companion/
│   │   ├── ConstellationEmotionCompanionApplication.java
│   │   │
│   │   ├── controller/
│   │   │   ├── AuthController.java
│   │   │   ├── UserController.java
│   │   │   ├── PetController.java
│   │   │   ├── DiaryController.java
│   │   │   └── ConstellationController.java
│   │   │
│   │   ├── entity/
│   │   │   ├── User.java
│   │   │   ├── UserAuth.java
│   │   │   ├── SmsCode.java
│   │   │   ├── LoginLog.java
│   │   │   ├── Pet.java
│   │   │   ├── PetInteraction.java
│   │   │   ├── Diary.java
│   │   │   ├── DiaryWeeklyReport.java
│   │   │   ├── Constellation.java
│   │   │   ├── ConstellationFortune.java
│   │   │   ├── CurrencyAccount.java
│   │   │   ├── RechargeRecord.java
│   │   │   ├── BluetoothDevice.java
│   │   │   └── DeviceCommunicationLog.java
│   │   │
│   │   ├── repository/
│   │   │   ├── UserRepository.java
│   │   │   ├── UserAuthRepository.java
│   │   │   ├── SmsCodeRepository.java
│   │   │   ├── PetRepository.java
│   │   │   ├── DiaryRepository.java
│   │   │   ├── ConstellationRepository.java
│   │   │   └── ...
│   │   │
│   │   ├── service/
│   │   │   ├── AuthService.java
│   │   │   ├── UserService.java
│   │   │   ├── PetService.java
│   │   │   ├── DiaryService.java
│   │   │   ├── ConstellationService.java
│   │   │   ├── PaymentService.java
│   │   │   ├── BluetoothService.java
│   │   │   └── SmsService.java
│   │   │
│   │   ├── security/
│   │   │   ├── JwtProvider.java
│   │   │   ├── JwtAuthenticationFilter.java
│   │   │   ├── JwtAuthenticationEntryPoint.java
│   │   │   └── SecurityConfig.java
│   │   │
│   │   ├── dto/
│   │   │   ├── LoginRequest.java
│   │   │   ├── LoginResponse.java
│   │   │   ├── RegisterRequest.java
│   │   │   ├── UserResponse.java
│   │   │   ├── PetRequest.java
│   │   │   ├── DiaryRequest.java
│   │   │   └── ResponseResult.java
│   │   │
│   │   ├── exception/
│   │   │   ├── BusinessException.java
│   │   │   ├── UnauthorizedException.java
│   │   │   ├── GlobalExceptionHandler.java
│   │   │   └── ErrorCode.java
│   │   │
│   │   ├── util/
│   │   │   ├── JwtUtil.java
│   │   │   ├── DateUtil.java
│   │   │   ├── IdUtil.java
│   │   │   ├── EncryptUtil.java
│   │   │   └── ValidationUtil.java
│   │   │
│   │   ├── constant/
│   │   │   ├── Constants.java
│   │   │   ├── MessageConstant.java
│   │   │   ├── ErrorCode.java
│   │   │   └── BluetoothCommand.java
│   │   │
│   │   └── config/
│   │       ├── RedisConfig.java
│   │       ├── WebConfig.java
│   │       ├── DataInitializer.java
│   │       └── AsyncConfig.java
│   │
│   └── resources/
│       ├── application.properties (✅ 已更新)
│       ├── application-dev.properties (✅ 已创建)
│       ├── application-prod.properties (✅ 已创建)
│       ├── init-db.sql (✅ 已创建)
│       ├── static/
│       ├── templates/
│       └── i18n/
│
├── src/test/
│   └── java/com/constellation/emotion_companion/
│       ├── AuthServiceTests.java
│       ├── PetServiceTests.java
│       └── ...
│
└── frontend/
    ├── android/
    ├── ios/
    └── lib/
```

---

## 🔐 MySQL 本地快速启动

### 验证本地 MySQL

```bash
# 查看 MySQL 服务状态
wmic service where name="MySQL80" get status

# 如果未运行，启动服务
net start MySQL80

# 连接 MySQL
mysql -u root -p
# 输入密码（默认: root）
```

### 创建项目数据库

```sql
-- 方式1: 一键创建（推荐）
SOURCE src/main/resources/init-db.sql;

-- 方式2: 手动创建
CREATE DATABASE constellation_emotion CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE constellation_emotion;
-- 然后执行 init-db.sql 中的所有 CREATE TABLE 语句
```

### 验证数据库

```sql
USE constellation_emotion;
SHOW TABLES;  -- 应显示 20+ 个表

-- 验证12星座数据
SELECT * FROM t_constellation LIMIT 3;

-- 查看用户表结构
DESC m_user;
```

---

## 🚀 本地启动步骤总结

1. **确保 MySQL 正在运行**
   ```bash
   mysql -u root -p -e "SELECT 1"
   ```

2. **创建数据库**
   ```bash
   mysql -u root -p < src/main/resources/init-db.sql
   ```

3. **修改 application-dev.properties**（如需要）
   ```properties
   spring.datasource.password=your_mysql_password  # 改为你的密码
   ```

4. **启动应用**
   ```bash
   mvn clean install
   mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
   ```

5. **验证运行**
   ```bash
   curl http://localhost:8082/api
   # 或访问 http://localhost:8082/api 在浏览器中
   ```

---

## ✅ MySQL 行不行？

**答案: 绝对可以！** ✅

### 为什么 MySQL 适合这个项目

| 评估维度 | 评分 | 原因 |
|---------|------|------|
| **数据一致性** | ⭐⭐⭐⭐⭐ | ACID事务支持，适合金融/支付数据 |
| **并发能力** | ⭐⭐⭐⭐⭐ | MySQL 8.0+ 新增窗口函数、JSON函数 |
| **可扩展性** | ⭐⭐⭐⭐ | 分库分表方案成熟（后期可实施） |
| **社区活跃度** | ⭐⭐⭐⭐⭐ | 最活跃的关系数据库 |
| **与Java生态** | ⭐⭐⭐⭐⭐ | Spring Data JPA完美支持 |
| **本地开发体验** | ⭐⭐⭐⭐⭐ | 安装简单，配置友好 |
| **成本** | ⭐⭐⭐⭐⭐ | 开源免费 |

### MySQL 适用场景分析

✅ **完全适合**
- 用户账户系统（ACID事务保证）
- 情绪日记（结构化数据）
- 玩具养成（状态管理）
- 支付记录（数据一致性关键）
- 登录日志（顺序写入）

⚠️ **可选组件** （如需可加Redis缓存）
- 短信验证码（Redis+MySQL混合）
- 玩具状态实时同步（Redis缓存+MySQL持久化）
- 运势数据（MySQL缓存结果，Redis加速查询）

❌ **不适合的场景** （此项目无）
- 实时流数据（日志系统）
- 高频发送消息（IM系统）
- 海量时序数据（监控系统）

### 性能预估

```
场景模型：
- 并发用户: 10,000 (前期)
- 每日注册: 1,000 用户
- 平均API响应: < 100ms

MySQL 8.0 性能指标：
- 连接数: 可支持 10,000+
- 事务吞吐: ~10,000 TPS
- 存储空间: 初期 < 1GB

结论: MySQL 足以支撑初期业务，无需担心性能
```

### 后期优化方案（可选）

```
阶段1（现在）: MySQL 单机 + 本地开发
            ↓
阶段2（用户 > 50K）: MySQL 主从 + Redis 缓存
            ↓
阶段3（用户 > 500K）: MySQL 分库分表 + 读写分离 + Redis集群
            ↓
阶段4（用户 > 5M）: 数据仓库 + 消息队列 + 微服务架构
```

---

## 📝 立即行动清单

### ✅ 已完成 (不需要做)
- [x] pom.xml 更新为最新配置
- [x] 项目标识更新为 emotion-companion
- [x] application-dev.properties 创建（开发环境）
- [x] application-prod.properties 创建（生产环境）
- [x] init-db.sql 完整数据库设计
- [x] LOCAL_SETUP_GUIDE.md 快速启动指南

### ⏳ 需要立即做
- [ ] 按照 LOCAL_SETUP_GUIDE.md 初始化本地MySQL
- [ ] 启动应用验证环境配置
- [ ] 重命名包路径为 com.constellation
- [ ] 实现 JWT 工具类
- [ ] 实现统一响应格式
- [ ] 实现全局异常处理

### 📅 计划（按优先级）
1. 完成认证系统（1周）
2. 完成玩具养成系统（1周）
3. 完成情绪日记系统（3天）
4. 完成星座系统（3天）
5. 集成蓝牙模块（需求明确）

---

## 📞 关键决策

| 决策 | 方案 | 原因 |
|------|------|------|
| 数据库 | **MySQL 8.0+** | 成熟稳定，Spring JPA完美支持 |
| JDK | **Java 17** | LTS版本，性能好，Spring Boot 3.3 要求 |
| 认证 | **JWT + JJWT** | 无状态，适合移动/分布式架构 |
| 缓存 | **Redis** | 验证码、会话、实时数据的标准方案 |
| 环境配置 | **Profile + YAML** | 支持多环境，便于CI/CD |

---

**现在准备好启动项目了！** 🚀
