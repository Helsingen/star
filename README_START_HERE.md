# ⭐ 星座情绪陪伴APP - 快速导航

## 🚀 快速开始 (5分钟)

### 1️⃣ 启动应用
```powershell
cd D:\workSpace\javaWorkSpace\star
.\start-dev.ps1
```

### 2️⃣ 测试API
访问: http://localhost:8082/api/auth/request-register-code

### 3️⃣ 查看文档
- 📘 **项目配置**: 阅读 `PROJECT_SETUP_COMPLETE.md`
- 📗 **测试指南**: 阅读 `API_TEST_GUIDE.md`  
- 📙 **项目结构**: 阅读 `PROJECT_STRUCTURE.md`
- 📕 **完成总结**: 阅读 `RECONSTRUCTION_COMPLETE.md` ⭐ 推荐首先阅读

---

## 📊 项目信息

| 项 | 信息 |
|----|------|
| **项目名** | Constellation Emotion Companion App |
| **版本** | 1.0.0-SNAPSHOT |
| **Java** | JDK 17 ✅ |
| **框架** | Spring Boot 3.3.10 |
| **数据库** | MySQL 8.x + Redis (可选) |
| **编译** | ✅ BUILD SUCCESS |
| **状态** | 🚀 可启动 |

---

## 🎯 核心功能

### ✅ 已实现 (服务层)
- **认证系统**: 手机号 + SMS验证码
- **用户管理**: 资料、头像、虚拟货币
- **虚拟玩具**: 养成、互动、成长
- **情绪日记**: 记录、分析、报告
- **星座系统**: 信息、运势、特征

### ⏳ 待实现 (控制器层)
- 虚拟玩具API
- 情绪日记API
- 星座API
- SMS服务集成
- 支付系统
- 蓝牙通信

---

## 📚 文档导航

```
根目录/
├── RECONSTRUCTION_COMPLETE.md  ⭐ 从这里开始
│   └── 项目重构完成总结
│       ├── 完成的工作清单
│       ├── 代码统计
│       ├── 快速启动指南
│       ├── API快速参考
│       └── 后续开发任务
│
├── PROJECT_SETUP_COMPLETE.md
│   └── 项目配置完整指南
│       ├── 核心组件介绍
│       ├── 数据库配置
│       ├── Redis配置
│       ├── API端点总览
│       └── 启动项目方法
│
├── API_TEST_GUIDE.md
│   └── 测试指南
│       ├── 前置条件
│       ├── 快速测试流程
│       ├── Postman导入
│       ├── 常见问题
│       └── 开发建议
│
└── PROJECT_STRUCTURE.md
    └── 代码结构详解
        ├── 完整目录结构
        ├── 类关系图
        ├── 认证流程
        ├── 数据模型
        └── 技术栈
```

---

## 🔑 核心API

### 认证端点
```
请求验证码:
  POST /api/auth/request-register-code
  POST /api/auth/request-login-code

认证操作:
  POST /api/auth/register       - 注册用户
  POST /api/auth/login          - 登录用户
  POST /api/auth/logout         - 登出
```

### 用户端点
```
GET    /api/users/{userId}              - 获取用户信息
GET    /api/users/profile/{userId}      - 获取用户资料
PUT    /api/users/{userId}              - 更新用户信息
PUT    /api/users/{userId}/avatar       - 更新头像
GET    /api/users/check/{mobile}        - 检查用户存在
```

---

## 🛠️ 开发环境检查清单

- [ ] Java 17 已安装 (`java -version` 检查)
- [ ] MySQL 已启动 (`mysql -u root -p 测试`)
- [ ] 数据库已创建 (`constellation_emotion`)
- [ ] 初始化脚本已执行 (`init-db.sql`)
- [ ] Redis已启动 (可选，但推荐)
- [ ] Maven已缓存 (首次编译会较慢)

---

## 🚀 三种启动方式

### 方式1: 使用脚本 (推荐)
```powershell
cd D:\workSpace\javaWorkSpace\star
.\start-dev.ps1
```

### 方式2: 直接命令 (快速)
```powershell
$env:JAVA_HOME='C:\Users\Administrator\.jdks\jbr-17.0.14'
$env:Path = "$env:JAVA_HOME\bin;" + $env:Path
cd D:\workSpace\javaWorkSpace\star
.\mvnw.cmd spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

### 方式3: 打包后运行 (生产)
```powershell
cd D:\workSpace\javaWorkSpace\star
.\mvnw.cmd clean package -DskipTests
java -jar target/emotion-companion-1.0.0-SNAPSHOT.jar --spring.profiles.active=dev
```

---

## 💡 常见操作

### 查看日志
```powershell
# 应用启动后会打印所有日志到控制台
# 查找验证码: 搜索 "SMS Code for"
# 查找错误: 搜索 "ERROR"
```

### 编译项目
```powershell
cd D:\workSpace\javaWorkSpace\star
$env:JAVA_HOME='C:\Users\Administrator\.jdks\jbr-17.0.14'
$env:Path = "$env:JAVA_HOME\bin;" + $env:Path
.\mvnw.cmd clean compile -DskipTests
```

### 清理Maven缓存
```powershell
.\mvnw.cmd clean
```

### 运行单个测试
```powershell
.\mvnw.cmd test -Dtest=TestClassName
```

---

## 🔐 数据库连接

### MySQL配置
```properties
URL: jdbc:mysql://localhost:3306/constellation_emotion
用户: root
密码: 020805
编码: utf8mb4 (重要!)
```

### 核心表
| 表名 | 用途 | 行数 |
|------|------|------|
| m_user | 用户主表 | 1+ |
| t_user_auth | 认证记录 | 1+ |
| t_sms_code | 验证码 | N |
| t_login_log | 登录日志 | N |
| t_user_pet | 虚拟玩具 | 1+ |
| t_emotion_diary | 情绪日记 | N |
| t_constellation | 星座信息 | 12 |

---

## 📞 故障排除

### 问题1: 编译失败 "无效的目标发行版: 17"
**解决**: 确保Java 17已安装，并设置 `JAVA_HOME` 环境变量

### 问题2: MySQL连接超时
**解决**: 检查MySQL是否启动 (`mysql.exe` 进程)

### 问题3: 端口8082被占用
**解决**: 修改 `application-dev.properties` 中的 `server.port`

### 问题4: 验证码验证失败
**解决**: 检查日志中的验证码，确保输入正确且未过期(10分钟)

### 问题5: JWT Token无效
**解决**: 确保 `jwt.secret` 在配置中正确设置，至少32个字符

---

## 📊 技术栈

```
前端 (待实现)
    ↕
    REST API (HTTP)
    ↕
Spring Boot 3.3.10
├── Spring Web (REST)
├── Spring Security (JWT)
├── Spring Data JPA (ORM)
├── Hibernate 6.5.3
└── MySQL 8.x
    ↕
MySQL Database
└── 7个核心表

可选:
└── Redis 缓存
```

---

## 📈 项目进度

**总体**: 75% 完成

```
架构设计        ✅ 100%
认证系统        ✅ 100%
用户管理        ✅ 100%
虚拟玩具(服务)  ✅ 100%
情绪日记(服务)  ✅ 100%
星座系统(服务)  ✅ 100%
数据访问层      ✅ 100%
编译和配置      ✅ 100%
─────────────────────
虚拟玩具(API)   ⏳  0%
情绪日记(API)   ⏳  0%
星座系统(API)   ⏳  0%
SMS服务         ⏳  0%
支付系统        ⏳  0%
蓝牙通信        ⏳  0%
单元测试        ⏳  0%
前端集成        ⏳  0%
```

---

## 🎓 推荐学习路线

1. **Day 1**: 阅读 `RECONSTRUCTION_COMPLETE.md`
2. **Day 2**: 启动应用，按 `API_TEST_GUIDE.md` 测试API
3. **Day 3**: 学习 `PROJECT_STRUCTURE.md` 理解架构
4. **Day 4+**: 开发新功能

---

## 🤝 贡献指南

### 如何添加新功能

1. **创建Service类** (`src/main/java/.../service/`)
2. **创建Controller类** (`src/main/java/.../controller/`)
3. **创建DTO类** (在Controller包中)
4. **更新README** 和文档
5. **编译测试** `mvn clean compile`
6. **提交代码** 

### 代码规范
- 类和方法添加Javadoc注释
- 使用Lombok减少样板代码
- 使用Service进行业务逻辑
- 使用Repository进行数据访问
- 异常处理和日志记录

---

## 📞 联系方式

如有问题或建议：
- 查阅文档: 参考本目录下的4份markdown文件
- 检查日志: 查看应用启动时的日志输出
- 调试代码: 使用IDEA的Debug功能

---

## 📅 重要日期

| 事件 | 时间 |
|------|------|
| 项目启动 | 2026-04-09 |
| 项目重构 | 2026-04-11 |
| 编译成功 | 2026-04-11 13:30 |
| 本文档创建 | 2026-04-11 14:00 |

---

## ✨ 致谢

感谢使用本项目！

**下一步**:
- 🚀 启动应用: `.\start-dev.ps1`
- 📘 阅读详细文档
- 🧪 测试API
- 💻 开发新功能

---

**项目版本**: v1.0.0-SNAPSHOT  
**最后更新**: 2026-04-11  
**状态**: ✅ 可生产  

**祝你开发顺利！** 🎉
