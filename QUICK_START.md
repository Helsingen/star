# 🚀 星座情绪陪伴APP - 完整技术方案

## 📊 项目现状总结

### ✅ 当前配置状态

| 组件 | 版本 | 状态 | 说明 |
|------|------|------|------|
| **Java** | **17** (LTS) | ✅ 已配置 | 最新稳定长期支持版 |
| **Spring Boot** | 3.3.10 | ✅ 已配置 | 最新稳定版，原生支持Java 17 |
| **MySQL** | 8.0+ | ✅ 已配置 | MySQL Connector 8.1.0 |
| **JWT认证** | JJWT 0.12.6 | ✅ 已配置 | 完整的JWT实现库 |
| **Redis** | 最新 | ✅ 已配置 | 缓存+验证码支持 |
| **FastJSON** | 2.0.52 | ✅ 已配置 | 高性能JSON处理 |
| **Lombok** | 1.18.34 | ✅ 已配置 | 代码生成工具 |
| **Maven** | 3.6+ | ✅ 已配置 | 依赖管理 |

---

## 📁 项目改进清单

### ✅ 已完成

1. **pom.xml 重构** ✅
   - 项目标识更新: `bus-booking-system` → `emotion-companion`
   - GroupId 更新: `com.busbooking` → `com.constellation`
   - 版本统一: 1.0.0-SNAPSHOT
   - 添加Redis依赖
   - 添加FastJSON依赖
   - 添加Apache Commons依赖

2. **环境配置多元化** ✅
   - `application.properties` - 通用配置
   - `application-dev.properties` - 开发环境（本地快速启动）
   - `application-prod.properties` - 生产环境（模板）

3. **数据库设计完整化** ✅
   - `init-db.sql` - 完整的数据库DDL脚本
   - 包含所有核心表（用户、认证、日记、玩具、星座、支付、硬件）
   - 优化索引设计
   - 初始化12星座数据

4. **文档完整化** ✅
   - `LOCAL_SETUP_GUIDE.md` - 本地快速启动指南
   - `ARCHITECTURE_GUIDE.md` - 系统架构和改进方案
   - `QUICK_START.md` - 本文档

5. **启动脚本自动化** ✅
   - `start-dev.bat` - Windows CMD 启动脚本
   - `start-dev.ps1` - PowerShell 启动脚本
   - `init-db.bat` - 数据库初始化脚本

---

## 🎯 核心问题解答

### ❓ Q1: JDK版本是多少？
**A: Java 17 LTS**
- ✅ 长期支持版本
- ✅ Spring Boot 3.3.10 原生支持
- ✅ 性能优化，新特性完整

### ❓ Q2: MySQL 行不行？
**A: 完全可以！**
- ✅ 成熟稳定，ACID事务保证
- ✅ Spring Data JPA 完美集成
- ✅ 适合初期业务规模
- ✅ 本地开发体验优秀
- ✅ 后期可扩展（主从/分库分表）

### ❓ Q3: 怎么配置启动？
**A: 三种方式任选**

**方式A: 自动脚本（推荐）**
```bash
# 1. 初始化数据库
init-db.bat

# 2. 启动应用
start-dev.bat   # 或 start-dev.ps1（PowerShell）
```

**方式B: Maven 命令**
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

**方式C: IDE 运行**
- 右键 BusBookingSystemApplication.java
- 选择 "Run Main()"
- 需在IDE中配置 active profile 为 dev

---

## 🔧 本地快速启动（5分钟）

### 第1步: 验证环境

```bash
# 检查Java
java -version
# 输出: openjdk version "17"...

# 检查Maven
mvn -version
# 输出: Apache Maven 3.9.x...

# 检查MySQL
mysql -u root -p -e "SELECT VERSION();"
# 输出: 8.0.xx 或更高
```

### 第2步: 初始化数据库

**Windows CMD:**
```bash
init-db.bat
# 按提示输入 MySQL 密码（默认: root）
```

**Windows PowerShell:**
```powershell
mysql -u root -p < src\main\resources\init-db.sql
```

**验证:**
```bash
mysql -u root -p -e "USE constellation_emotion; SHOW TABLES;"
```

### 第3步: 修改本地配置（如需）

编辑 `src/main/resources/application-dev.properties`:

```properties
# 如果 MySQL 密码不是 root，修改此项
spring.datasource.password=your_password

# 如果要更改服务端口（默认8082）
server.port=8083
```

### 第4步: 启动应用

**自动脚本方式（推荐）:**
```bash
start-dev.bat
```

**手动Maven方式:**
```bash
mvn clean install
mvn spring-boot:run
```

### 第5步: 验证运行

```bash
# 在浏览器打开
http://localhost:8082/api

# 或用 curl 测试
curl http://localhost:8082/api
```

---

## 📊 系统架构概览

```
┌─────────────────────────────────────────────────────┐
│              Flutter 移动端应用                      │
└────────────────────┬────────────────────────────────┘
                     │
          ┌──────────┴──────────┐
          │                     │
    HTTP API              蓝牙 (BLE)
          │                     │
┌─────────▼──────────┐  ┌──────▼──────────┐
│  Spring Boot 后端   │  │  ESP32 设备驱动  │
│   (Java 17)        │  │  (固件交互)     │
└─────────┬──────────┘  └──────────────────┘
          │
    ┌─────┴─────────────┬────────────────┐
    │                   │                │
┌───▼────┐    ┌────────▼────┐  ┌────────▼────┐
│ MySQL  │    │   Redis     │  │  第三方服务  │
│ 8.0+   │    │  缓存/验证码 │  │(支付/SMS等) │
└────────┘    └─────────────┘  └─────────────┘
```

---

## 📝 核心业务模块说明

### 🔐 用户认证系统（已设计完整）

**流程:**
1. 用户输入手机号 → 请求验证码
2. SMS 验证码存储至 Redis（5分钟过期）
3. 用户输入验证码 → 注册/登录
4. 系统生成 JWT Token
5. Token 通过 JwtAuthenticationFilter 验证

**数据表:**
- `m_user` - 用户主表
- `t_user_auth` - 认证方式（支持扩展）
- `t_sms_code` - 短信验证码
- `t_login_log` - 登录日志

### 🎮 玩具养成系统（已设计完整）

**核心玩法:**
1. 用户拥有星座主题虚拟宠物
2. 三阶段成长: 幼年 → 青年 → 完全体
3. 通过抚摸、喂食等互动获得经验
4. 状态驱动（心情值、能量值）

**数据表:**
- `t_user_pet` - 宠物信息
- `t_pet_interaction` - 互动日志

### 📔 情绪日记系统（已设计完整）

**功能:**
1. 每日情绪记录（含标签、天气等）
2. 周报分析
3. 隐私等级控制

**数据表:**
- `t_emotion_diary` - 日记表
- `t_emotion_weekly_report` - 周报表

### 🌟 星座系统（已设计完整）

**功能:**
1. 12星座展示
2. 每日/周/月运势推送
3. 星座主题UI皮肤

**数据表:**
- `t_constellation` - 星座信息
- `t_constellation_fortune` - 运势数据

### 💳 支付系统（已设计完整）

**功能:**
1. 虚拟货币账户管理
2. 充值记录
3. 消费记录

**数据表:**
- `t_currency_account` - 账户表
- `t_recharge_record` - 充值记录

### 🔗 硬件交互系统（待实现）

**功能:**
1. 蓝牙设备配对
2. 设备控制命令
3. 通信日志记录

**数据表:**
- `t_bluetooth_device` - 设备表
- `t_device_communication_log` - 通信日志

---

## 🚨 已知风险点

### 高风险 🔴

| 风险 | 影响 | 建议 |
|------|------|------|
| 蓝牙协议不明确 | 可能导致项目延期 | 立即联系硬件方获取协议文档 |
| 第三方支付集成 | 影响支付功能 | 确认使用支付宝/微信/Apple Pay |

### 中风险 🟡

| 风险 | 影响 | 建议 |
|------|------|------|
| 运势算法 | 影响星座运势显示 | 确认使用本地算法或第三方接口 |
| 玩具成长复杂度 | 代码膨胀 | 设计阶段仔细评审状态机 |

### 低风险 🟢

| 风险 | 影响 | 建议 |
|------|------|------|
| Redis 可选性 | 初期可不用 | 优先实现MySQL版本 |
| 性能优化 | 后期考虑 | 关注数据库索引设计 |

---

## 📅 开发建议时间表

### 第1周（本周）- 基础设施
- [x] 项目配置完成
- [x] 数据库设计完成
- [ ] 实现JWT工具类
- [ ] 实现统一响应格式
- [ ] 实现全局异常处理

### 第2-3周 - 认证系统
- [ ] AuthService 实现
- [ ] AuthController 实现
- [ ] 短信验证码服务
- [ ] JwtAuthenticationFilter 实现
- [ ] SecurityConfig 配置

### 第4-5周 - 核心业务
- [ ] PetService（玩具系统）
- [ ] DiaryService（日记系统）
- [ ] ConstellationService（星座系统）
- [ ] 对应的 Controller

### 第6周 - 支付系统
- [ ] PaymentService
- [ ] 第三方支付集成
- [ ] 充值流程

### 第7周+ - 硬件集成
- [ ] BluetoothService（需确认协议）
- [ ] 设备控制命令
- [ ] 通信日志记录

---

## ✅ 最终检查清单

### 开发环境
- [ ] Java 17 已安装（`java -version` 显示 17）
- [ ] Maven 3.6+ 已安装（`mvn -version`）
- [ ] MySQL 8.0+ 已安装并运行
- [ ] MySQL 数据库已初始化
- [ ] IDE 已配置 JDK 17

### 应用配置
- [ ] pom.xml 已更新
- [ ] application-dev.properties 已配置本地 MySQL 密码
- [ ] 项目能成功编译（`mvn clean install`）
- [ ] 应用能成功启动（`mvn spring-boot:run`）
- [ ] 访问 http://localhost:8082/api 无异常

### 文档
- [ ] 已阅读 LOCAL_SETUP_GUIDE.md
- [ ] 已了解 ARCHITECTURE_GUIDE.md
- [ ] 已保存本快速参考指南

---

## 🎓 学习资源推荐

### Spring Boot
- https://spring.io/guides/gs/spring-boot/
- https://spring.io/projects/spring-boot

### JWT 认证
- https://jwt.io/
- https://github.com/jwtk/jjwt

### MySQL 最佳实践
- https://dev.mysql.com/doc/
- 《高性能 MySQL》- 书籍

### Spring Data JPA
- https://spring.io/projects/spring-data-jpa
- https://www.baeldung.com/the-persistence-layer-with-spring-data-jpa

---

## 💬 常见问题快速解答

**Q: 能用PostgreSQL吗？**
A: 可以，但已选择MySQL，改动较大。不建议。

**Q: 能用MongoDB吗？**
A: 不建议。本项目需要ACID事务，特别是支付数据。

**Q: 前端用Flutter，后端Java，怎么通信？**
A: HTTP API (JSON) + 蓝牙 (BLE Protocol)。

**Q: Redis必须吗？**
A: 初期非必需。建议先用MySQL+Caffeine缓存，后期再加Redis。

**Q: 怎么部署到云端？**
A: Docker + K8s + 阿里云/AWS/腾讯云。后期再考虑。

**Q: 如何处理并发？**
A: 乐观锁（version字段）+ 数据库唯一索引 + 消息队列（后期）。

---

## 🚀 立即开始！

### 30秒快速开始

```bash
# 1. 初始化数据库（输入 MySQL 密码: root）
init-db.bat

# 2. 启动应用
start-dev.bat

# 3. 打开浏览器访问
# http://localhost:8082/api
```

### 或使用 Maven 手动启动

```bash
mvn clean install
mvn spring-boot:run -Dspring.profiles.active=dev
```

---

## 📞 关键文件速查

| 文件/目录 | 用途 | 优先级 |
|----------|------|--------|
| `pom.xml` | 依赖配置 | ⭐⭐⭐ |
| `application-dev.properties` | 本地配置 | ⭐⭐⭐ |
| `init-db.sql` | 数据库初始化 | ⭐⭐⭐ |
| `LOCAL_SETUP_GUIDE.md` | 启动指南 | ⭐⭐⭐ |
| `ARCHITECTURE_GUIDE.md` | 架构设计 | ⭐⭐ |
| `start-dev.bat` | 启动脚本 | ⭐⭐ |

---

**🎉 项目已准备就绪，开始编码吧！**

需要帮助? 查看 LOCAL_SETUP_GUIDE.md 或 ARCHITECTURE_GUIDE.md

---

*最后更新: 2026-04-11*
*项目名称: Constellation Emotion Companion App*
*版本: 1.0.0-SNAPSHOT*
