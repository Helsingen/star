# PowerShell 编译命令指南

## ❌ 错误的命令 (PowerShell 不支持 &&)

```powershell
cd D:\workSpace\javaWorkSpace\star && mvn clean compile
```

**错误信息:**
```
标记"&&"不是此版本中的有效语句分隔符。
```

---

## ✅ 正确的 PowerShell 命令

### 方法1: 使用 ; (分号)

```powershell
cd D:\workSpace\javaWorkSpace\star; mvn clean compile
```

### 方法2: 分两行执行

```powershell
cd D:\workSpace\javaWorkSpace\star
mvn clean compile
```

### 方法3: 使用管道 (如果需要查看最后50行)

```powershell
cd D:\workSpace\javaWorkSpace\star; mvn clean compile | Select-Object -Last 50
```

### 方法4: 完整的编译和启动

```powershell
cd D:\workSpace\javaWorkSpace\star; mvn clean compile; mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

---

## 📋 现在立即编译

选择上面的 **方法1** 或 **方法2** 执行：

### 推荐: 方法2 (最清晰)

```powershell
cd D:\workSpace\javaWorkSpace\star
mvn clean compile
```

---

## 🎯 预期的成功输出

编译成功后你会看到:

```
[INFO] Building Constellation Emotion Companion App 1.0.0-SNAPSHOT
[INFO] --------------------------------[ jar ]---------------------------------
[INFO] --- maven-clean-plugin:3.2.0:clean (default-clean) @ emotion-companion ---
[INFO] Deleting target
[INFO] --- maven-compiler-plugin:3.13.0:compile (default-compile) @ emotion-companion ---
[INFO] Compiling 17 source files
[INFO] BUILD SUCCESS
[INFO] --------------------------------
[INFO] Total time:  15.234 s
```

---

## ⚠️ 可能遇到的编译错误

### 错误1: "找不到符号: 类 Bus"

**原因:** 还有其他地方导入了Bus类

**解决:** 删除那些文件或修改导入

### 错误2: "重复的类定义"

**原因:** 文件中有重复的类或方法

**解决:** 检查User.java或其他Entity文件是否有重复代码

---

## ✅ 已修复

User.java 文件末尾的重复代码已删除 ✅

现在可以安全地编译了！

