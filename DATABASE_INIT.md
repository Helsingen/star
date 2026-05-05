# 数据库初始化脚本 - 本地快速启动

## 一键数据库初始化

### 方式1️⃣ : PowerShell一条命令创建数据库

```powershell
mysql -u root -p020805 -e "CREATE DATABASE IF NOT EXISTS constellation_emotion CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci; USE constellation_emotion; SHOW TABLES;"
```

### 方式2️⃣ : 使用SQL文件初始化（推荐）

```powershell
# Windows PowerShell
mysql -u root -p020805 constellation_emotion < src\main\resources\init-db.sql

# 或使用批处理文件 (已提供)
.\init-db.bat
```

### 方式3️⃣ : 使用MySQL客户端手动执行

```bash
mysql -u root -p020805

# 在MySQL提示符下执行以下命令：
SOURCE src/main/resources/init-db.sql;
```

---

## 验证数据库是否创建成功

```bash
# 连接到MySQL
mysql -u root -p020805

# 查看数据库
SHOW DATABASES;

# 选择数据库
USE constellation_emotion;

# 查看所有表
SHOW TABLES;

# 查看表结构
DESC m_user;
DESC t_user_auth;
DESC t_sms_code;
DESC t_login_log;
```

---

## 数据库表说明

| 表名 | 说明 | 行数 |
|------|------|------|
| `m_user` | 用户主表（存储基础用户信息） | 0 (待初始化) |
| `t_user_auth` | 认证表（支持多种登录方式） | 0 (待初始化) |
| `t_sms_code` | 短信验证码表 | 0 (待初始化) |
| `t_login_log` | 登录日志表 | 0 (待初始化) |
| `t_user_pet` | 用户玩具表（虚拟养成） | 0 (待初始化) |
| `t_emotion_diary` | 情绪日记表 | 0 (待初始化) |
| `t_constellation` | 星座信息表 | 0 (待初始化) |

---

## 遇到的问题

### 错误: "Access denied for user 'root'@'localhost'"
**解决:** 检查MySQL密码 (当前配置为: `020805`)

### 错误: "Unknown database 'constellation_emotion'"
**解决:** 先创建数据库，再导入SQL

### 错误: "Character set 'utf8mb4' is not supported"
**解决:** 升级MySQL到8.0版本或以上

---

## 自动化初始化（Hibernate DDL）

项目已配置自动建表，启动应用时会自动：
1. 根据Entity类创建表
2. 添加缺失的列
3. 更新表结构

配置项：
```ini
# application-dev.properties
spring.jpa.hibernate.ddl-auto=update
```

可选值说明：
- `validate` - 仅验证，不创建
- `update` - 自动更新表结构（推荐开发用）
- `create` - 每次启动都删除并重建
- `create-drop` - 启动时创建，关闭时删除
- `none` - 不进行任何操作

---

**下一步:** 启动Spring Boot应用，会自动初始化表结构
