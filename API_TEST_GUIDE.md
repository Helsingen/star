# 星座情绪陪伴APP - API测试指南

## 前置条件

- ✅ 项目已编译成功
- ✅ MySQL已启动，数据库已初始化
- ✅ Redis已启动（可选，但推荐）
- ✅ 应用已在 `http://localhost:8082/api` 启动

## 快速测试流程

### 1. 请求注册验证码

```
POST http://localhost:8082/api/auth/request-register-code
Content-Type: application/json

{
  "mobile": "13800000001"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "验证码已发送，请查收"
}
```

**注意**: 验证码将打印在应用日志中（开发环境），格式为 `SMS Code for 13800000001: 123456 (for testing only, expires in 10 minutes)`

---

### 2. 注册用户

```
POST http://localhost:8082/api/auth/register
Content-Type: application/json

{
  "mobile": "13800000001",
  "smsCode": "123456",
  "nickname": "小仙女",
  "constellation": "白羊座"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "注册成功",
  "user": {
    "userId": 1,
    "uid": "550e8400-e29b-41d4-a716-446655440000",
    "mobile": "13800000001",
    "nickname": "小仙女",
    "constellation": "白羊座"
  }
}
```

---

### 3. 请求登录验证码

```
POST http://localhost:8082/api/auth/request-login-code
Content-Type: application/json

{
  "mobile": "13800000001"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "验证码已发送，请查收"
}
```

---

### 4. 登录用户

```
POST http://localhost:8082/api/auth/login
Content-Type: application/json

{
  "mobile": "13800000001",
  "smsCode": "123456"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "登录成功",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "userId": 1,
    "uid": "550e8400-e29b-41d4-a716-446655440000",
    "mobile": "13800000001",
    "nickname": "小仙女",
    "constellation": "白羊座",
    "starlight": 0
  }
}
```

**重要**: 保存返回的 `token`，后续请求需要在 `Authorization` 头中使用

---

### 5. 获取用户信息

```
GET http://localhost:8082/api/users/1
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**响应示例**:
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "uid": "550e8400-e29b-41d4-a716-446655440000",
    "mobile": "13800000001",
    "nickname": "小仙女",
    "avatarUrl": null,
    "gender": 0,
    "birthDate": null,
    "constellation": "白羊座",
    "bio": null,
    "status": 1,
    "starlight": 0,
    "createdAt": "2026-04-11T13:30:00",
    "updatedAt": "2026-04-11T13:30:00"
  }
}
```

---

### 6. 更新用户信息

```
PUT http://localhost:8082/api/users/1
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "nickname": "星座小天使",
  "gender": 2,
  "birthDate": "2000-03-21",
  "constellation": "白羊座"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "用户信息更新成功",
  "data": {
    "id": 1,
    "nickname": "星座小天使",
    "gender": 2,
    ...
  }
}
```

---

### 7. 检查用户是否存在

```
GET http://localhost:8082/api/users/check/13800000001
```

**响应示例**:
```json
{
  "code": 200,
  "exists": true
}
```

---

## 使用Postman导入测试

创建一个名为 `Constellation API.postman_collection.json` 的文件：

```json
{
  "info": {
    "name": "Constellation Emotion Companion API",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "Request Register Code",
      "request": {
        "method": "POST",
        "header": [
          {
            "key": "Content-Type",
            "value": "application/json"
          }
        ],
        "body": {
          "mode": "raw",
          "raw": "{\"mobile\": \"13800000001\"}"
        },
        "url": {
          "raw": "http://localhost:8082/api/auth/request-register-code",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8082",
          "path": ["api", "auth", "request-register-code"]
        }
      }
    },
    {
      "name": "Register",
      "request": {
        "method": "POST",
        "header": [
          {
            "key": "Content-Type",
            "value": "application/json"
          }
        ],
        "body": {
          "mode": "raw",
          "raw": "{\"mobile\": \"13800000001\", \"smsCode\": \"123456\", \"nickname\": \"小仙女\", \"constellation\": \"白羊座\"}"
        },
        "url": {
          "raw": "http://localhost:8082/api/auth/register",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8082",
          "path": ["api", "auth", "register"]
        }
      }
    }
  ]
}
```

---

## 常见问题

### Q1: 验证码如何获取？

**A**: 在开发环境，验证码会打印在应用日志中。示例：
```
[INFO] SMS Code for 13800000001: 123456 (for testing only, expires in 10 minutes)
```

在生产环境，需要集成真实的SMS服务提供商（如阿里云、腾讯云等）。

### Q2: JWT Token过期怎么办？

**A**: Token默认有效期为5小时。如果过期，需要重新登录获取新的Token。

### Q3: 如何添加JWT Token到请求头？

**A**: 在HTTP请求中添加以下头：
```
Authorization: Bearer <your-jwt-token>
```

### Q4: 为什么返回401 Unauthorized？

**A**: 可能原因：
1. Token缺失或格式错误
2. Token已过期
3. Token签名验证失败
4. 用户账户已禁用

---

## 后续开发建议

### 短期任务（本周）
- [ ] 实现虚拟玩具API
- [ ] 实现情绪日记API
- [ ] 实现星座API
- [ ] 添加单元测试

### 中期任务（本月）
- [ ] 集成真实SMS服务
- [ ] 实现支付系统
- [ ] 添加文件上传功能
- [ ] 性能测试和优化

### 长期任务
- [ ] 蓝牙硬件集成
- [ ] AI情绪分析
- [ ] 社交功能
- [ ] 运营后台

---

**更新时间**: 2026-04-11
**API版本**: v1
**状态**: ✅ 测试就绪
