# 项目结构总结

## 📁 目录结构

```
star/
├── .mvn/                                          # Maven配置
│   ├── jvm.config                                # JVM配置
│   └── wrapper/
│       └── maven-wrapper.properties
├── src/
│   ├── main/
│   │   ├── java/com/busbooking/bus_booking_system/
│   │   │   ├── BusBookingSystemApplication.java  # 主程序入口
│   │   │   ├── config/
│   │   │   │   └── DataInitializer.java          # 数据初始化
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java           # 认证控制器 ✅
│   │   │   │   ├── UserController.java           # 用户控制器 ✅
│   │   │   │   ├── BookingController.java        # [已弃用]
│   │   │   │   ├── BusController.java            # [已弃用]
│   │   │   │   └── PassengerController.java      # [已弃用]
│   │   │   ├── entity/
│   │   │   │   ├── User.java                     # 用户实体 ✅
│   │   │   │   ├── UserAuth.java                 # 用户认证表 ✅
│   │   │   │   ├── SmsCode.java                  # 短信验证码 ✅
│   │   │   │   ├── LoginLog.java                 # 登录日志 ✅
│   │   │   │   ├── UserPet.java                  # 虚拟玩具 ✅
│   │   │   │   ├── EmotionDiary.java             # 情绪日记 ✅
│   │   │   │   ├── Constellation.java            # 星座信息 ✅
│   │   │   │   ├── Bus.java                      # [已弃用]
│   │   │   │   ├── Booking.java                  # [已弃用]
│   │   │   │   └── Passenger.java                # [已弃用]
│   │   │   ├── repository/
│   │   │   │   ├── UserRepository.java           # 用户仓储 ✅
│   │   │   │   ├── UserAuthRepository.java       # 认证仓储 ✅
│   │   │   │   ├── SmsCodeRepository.java        # 验证码仓储 ✅
│   │   │   │   ├── LoginLogRepository.java       # 登录日志仓储 ✅
│   │   │   │   ├── UserPetRepository.java        # 玩具仓储 ✅
│   │   │   │   ├── EmotionDiaryRepository.java   # 日记仓储 ✅
│   │   │   │   ├── ConstellationRepository.java  # 星座仓储 ✅
│   │   │   │   ├── BusRepository.java            # [已弃用]
│   │   │   │   ├── BookingRepository.java        # [已弃用]
│   │   │   │   └── PassengerRepository.java      # [已弃用]
│   │   │   ├── service/
│   │   │   │   ├── AuthService.java              # 认证服务 ✅ NEW
│   │   │   │   ├── UserService.java              # 用户服务 ✅ UPDATED
│   │   │   │   ├── UserPetService.java           # 玩具服务 ✅ NEW
│   │   │   │   ├── EmotionDiaryService.java      # 日记服务 ✅ NEW
│   │   │   │   ├── ConstellationService.java     # 星座服务 ✅ NEW
│   │   │   │   ├── BookingService.java           # [已弃用]
│   │   │   │   ├── BusService.java               # [已弃用]
│   │   │   │   └── PassengerService.java         # [已弃用]
│   │   │   └── security/
│   │   │       ├── JwtUtil.java                  # JWT工具 ✅ UPDATED
│   │   │       ├── JwtAuthenticationFilter.java  # JWT过滤器
│   │   │       ├── UserDetailsServiceImpl.java    # 用户详情服务 ✅ UPDATED
│   │   │       └── SecurityConfig.java           # 安全配置
│   │   └── resources/
│   │       ├── application.properties            # 通用配置
│   │       ├── application-dev.properties        # 开发配置 ✅ UPDATED
│   │       ├── application-prod.properties       # 生产配置
│   │       └── init-db.sql                       # 数据库初始化脚本
│   └── test/                                      # 测试代码
└── pom.xml                                        # Maven项目配置

```

## 📊 核心类关系图

```
┌─────────────────────────────────────────────────────────────┐
│                      HTTP请求                               │
└────────────────────┬──────────────────────────────────────┘
                     │
         ┌───────────┴──────────┬──────────────┬──────────────┐
         │                      │              │              │
    AuthController         UserController  PetController DairyController
    (认证接口)           (用户接口)      (虚拟玩具)   (情绪日记)
         │                      │              │              │
         │                      │              │              │
    AuthService            UserService    UserPetService EmotionDiaryService
    (认证业务)            (用户业务)      (玩具业务)   (日记业务)
         │                      │              │              │
    ┌────┴────┬─────────────────┴─────┬────────┴────┬────────┴─────┐
    │          │                       │             │               │
UserRepository UserAuthRepository SmsCodeRepository UserPetRepository...
(用户数据)     (认证数据)        (验证码)      (玩具数据)
    │          │                       │             │
    └────┬─────┴───────────────────────┴─────────────┴────────────┐
         │                                                         │
    ┌────▼─────────────────────────────────────────────────────┐
    │                  MySQL Database                           │
    │  (m_user, t_user_auth, t_sms_code, t_user_pet, etc.)     │
    └─────────────────────────────────────────────────────────┘

```

## 🔄 认证流程

```
用户请求验证码
    │
    ▼
AuthController.requestRegisterCode()
    │
    ▼
AuthService.requestRegisterCode()
    │
    ▼
SmsCodeRepository.save(SmsCode)
    │
    ▼
返回验证码给用户

用户提交注册信息+验证码
    │
    ▼
AuthController.register()
    │
    ▼
AuthService.register()
    ├─ 验证验证码 (SmsCodeRepository)
    ├─ 创建用户 (UserService + UserRepository)
    ├─ 创建认证记录 (UserAuthRepository)
    └─ 返回用户信息
    │
    ▼
返回JWT Token给客户端
```

## 🔐 JWT Token使用

```
登录后获得Token:
  Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...

后续请求添加Token:
  GET /api/users/1
  Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...

JwtAuthenticationFilter处理:
  1. 从请求头中提取Token
  2. 验证Token的有效性
  3. 获取用户信息
  4. 设置Security Context
  5. 允许请求通过
```

## 📦 数据模型

### 用户系统
```
m_user (用户主表)
├── id (主键)
├── uid (唯一标识)
├── mobile (手机号) - UNIQUE
├── nickname (昵称)
├── avatarUrl (头像)
├── gender (性别: 0-保密, 1-男, 2-女)
├── birthDate (出生日期)
├── constellation (星座)
├── bio (个人简介)
├── status (状态: 0-禁用, 1-启用)
├── starlight (星光值 - 虚拟货币)
├── version (乐观锁版本)
├── createdAt (创建时间)
├── updatedAt (更新时间)
└── deletedAt (删除时间 - 软删除)

t_user_auth (认证表)
├── id (主键)
├── userId (用户ID)
├── authType (认证方式: mobile, email, wechat等)
├── authKey (认证标识)
├── passwordHash (密码哈希)
├── isPrimary (是否主认证)
├── verified (是否已验证)
├── verifiedAt (验证时间)
├── version (乐观锁版本)
├── createdAt (创建时间)
└── updatedAt (更新时间)

t_sms_code (验证码表)
├── id (主键)
├── mobile (手机号)
├── code (验证码)
├── codeType (类型: register, login等)
├── isUsed (是否已使用)
├── usedAt (使用时间)
├── ipAddress (请求IP)
├── expireTime (过期时间)
└── createdAt (创建时间)

t_login_log (登录日志)
├── id (主键)
├── userId (用户ID)
├── ipAddress (登录IP)
├── userAgent (浏览器信息)
├── loginType (登录类型)
├── loginStatus (状态: 1-成功, 0-失败)
├── failureReason (失败原因)
└── createdAt (创建时间)
```

### 虚拟玩具系统
```
t_user_pet (虚拟玩具表)
├── id (主键)
├── userId (用户ID)
├── petName (玩具名称)
├── petType (类型 - 对应星座)
├── level (等级: 1-幼年, 2-青年, 3-完全体)
├── experience (经验值)
├── moodValue (心情值 0-100)
├── energyValue (能量值 0-100)
├── lastFedAt (上次喂食时间)
├── lastStrokedAt (上次抚摸时间)
├── createdAt (创建时间)
└── updatedAt (更新时间)
```

### 情绪日记系统
```
t_emotion_diary (情绪日记表)
├── id (主键)
├── userId (用户ID)
├── moodLevel (心情等级 1-5)
├── moodTag (心情标签)
├── content (日记内容)
├── isPublic (是否公开)
├── createdAt (创建时间)
└── updatedAt (更新时间)
```

### 星座系统
```
t_constellation (星座表)
├── id (主键)
├── constellationName (星座名称) - UNIQUE
├── iconUrl (图标URL)
├── description (描述)
├── dateRange (日期范围)
├── characteristics (特征)
├── createdAt (创建时间)
└── updatedAt (更新时间)
```

## ✅ 已完成的工作

- ✅ 移除所有Bus相关的代码
- ✅ 修复MySQL编码问题 (utf8 → utf8mb4)
- ✅ 重构认证系统 (基于手机号 + 短信验证码)
- ✅ 创建完整的用户服务层
- ✅ 实现虚拟玩具养成系统
- ✅ 实现情绪日记系统
- ✅ 实现星座系统
- ✅ 更新JWT认证
- ✅ 项目编译成功 🎉

## ⏳ 待完成的工作

- ⏳ 创建虚拟玩具API控制器
- ⏳ 创建情绪日记API控制器
- ⏳ 创建星座API控制器
- ⏳ 集成真实SMS服务
- ⏳ 实现蓝牙硬件通信接口
- ⏳ 实现支付系统
- ⏳ 添加前端集成
- ⏳ 单元和集成测试
- ⏳ 性能优化和缓存策略

## 🔧 技术栈

| 组件 | 版本 | 说明 |
|------|------|------|
| Java | 17 LTS | JDK版本 |
| Spring Boot | 3.3.10 | 框架 |
| Spring Data JPA | 3.3.10 | ORM |
| Spring Security | 6.3.8 | 安全 |
| MySQL | 8.x | 数据库 |
| Redis | Latest | 缓存(可选) |
| Lombok | 1.18.34 | 代码生成 |
| JJWT | 0.12.6 | JWT |
| Hibernate | 6.5.3.Final | JPA实现 |
| HikariCP | 5.1.0 | 连接池 |

---

**最后更新**: 2026-04-11T13:30:00  
**项目状态**: ✅ 编译成功，可以启动开发服务器  
**建议开发流程**: 
1. 本地启动应用 → `.\start-dev.ps1`
2. 测试API → 参考 `API_TEST_GUIDE.md`
3. 实现虚拟玩具、日记、星座的控制器
4. 集成前端应用
