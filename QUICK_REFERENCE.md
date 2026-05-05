# 🎯 快速参考卡 (打印或贴在显示器上)

## ⚡ 3分钟启动命令

```powershell
# 1️⃣ 创建数据库 (20秒)
mysql -u root -p020805 -e "CREATE DATABASE IF NOT EXISTS constellation_emotion CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 2️⃣ 编译项目 (1-2分钟)
cd D:\workSpace\javaWorkSpace\star
mvn clean install -DskipTests

# 3️⃣ 启动应用 (30秒)
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

✅ 成功标志: `Tomcat started on port(s): 8082`

---

## 📌 关键信息

| 项目 | 值 |
|------|-----|
| **JDK** | 17+ ⭐ |
| **Spring Boot** | 3.3.10 |
| **MySQL** | 8.0+ |
| **数据库** | constellation_emotion |
| **用户** | root |
| **密码** | 020805 |
| **API端口** | 8082 |
| **API地址** | http://localhost:8082/api |

---

## 📚 文档导航

| 需求 | 打开文件 |
|------|---------|
| 最快启动 | **RUN_NOW.md** ⚡ |
| 项目导航 | **START_HERE.md** |
| 快速配置 | **QUICK_CONFIG.md** |
| 完整方案 | **ENGINEERING_CONFIG.md** |
| 问题排查 | **ENGINEERING_CONFIG.md** (第八部分) |
| 文档索引 | **DOCUMENTATION_INDEX.md** |

---

## 🔧 常用命令

```powershell
# 启动应用
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"

# 打包
mvn package -DskipTests

# 清理
mvn clean

# 依赖树
mvn dependency:tree

# 测试
mvn test
```

---

## ⚠️ 常见问题快速解决

### MySQL连接失败
```powershell
# 检查MySQL运行
mysql -u root -p020805 -e "SELECT 1;"
```

### Redis连接异常
```ini
# 编辑 application-dev.properties
# 注释掉Redis配置
# spring.data.redis.host=localhost
```

### 端口被占用
```ini
# 编辑 application-dev.properties
server.port=8083
```

### 依赖下载慢
```xml
<!-- 编辑 ~/.m2/settings.xml 使用阿里镜像 -->
<url>https://maven.aliyun.com/repository/central</url>
```

---

## 📖 按顺序阅读

1. **RUN_NOW.md** (3分钟)
2. **START_HERE.md** (5分钟)
3. **QUICK_CONFIG.md** (10分钟)
4. 启动应用
5. **ENGINEERING_CONFIG.md** (需要时查看)

---

## ✅ 检查清单

启动前:
- [ ] Java 版本 >= 17
- [ ] MySQL 运行
- [ ] Maven 已安装
- [ ] 在项目根目录

启动中:
- [ ] 数据库创建成功
- [ ] Maven编译成功
- [ ] Tomcat启动成功

启动后:
- [ ] 能访问 http://localhost:8082/api
- [ ] 无error日志
- [ ] 数据库表自动创建

---

## 🎨 开发快速参考

```java
// 修改完代码后
// Ctrl+C 停止应用
// 重新启动应用即可

// 查看SQL语句
// 应用启动后会在控制台输出所有SQL
```

---

## 🌍 API测试

```bash
# 使用curl测试
curl http://localhost:8082/api/

# 或使用Postman
# 导入后将URL改为 http://localhost:8082/api/...
```

---

**创建时间:** 2026-04-11  
**打印版:** 建议打印此卡，贴在显示器上
