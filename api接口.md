# Frontend API

## Base
- Base URL: `http://localhost:8082`
- JSON: `Content-Type: application/json`
- Auth Header (登录后接口都要带): `Authorization: Bearer <token>`

## Response
```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

---

## 1) 认证

### 1.1 请求注册验证码
- `POST /api/auth/request-register-code`

Request
```json
{
  "mobile": "13800000001"
}
```

Response
```json
{
  "code": 200,
  "message": "验证码已发送，请查收"
}
```

### 1.2 注册
- `POST /api/auth/register`

Request
```json
{
  "mobile": "13800000001",
  "smsCode": "123456",
  "nickname": "小仙女",
  "constellation": "白羊座"
}
```

Response
```json
{
  "code": 200,
  "message": "注册成功",
  "user": {
    "userId": 1001,
    "uid": "fc818135-b50b-4860-80cb-9bc9728d6160",
    "mobile": "13800000001",
    "nickname": "小仙女",
    "constellation": "白羊座"
  }
}
```

### 1.3 请求登录验证码
- `POST /api/auth/request-login-code`

Request
```json
{
  "mobile": "13800000001"
}
```

Response
```json
{
  "code": 200,
  "message": "验证码已发送，请查收"
}
```

### 1.4 登录
- `POST /api/auth/login`

Request
```json
{
  "mobile": "13800000001",
  "smsCode": "123456"
}
```

Response
```json
{
  "code": 200,
  "message": "登录成功",
  "token": "<jwt>",
  "user": {
    "userId": 1001,
    "uid": "fc818135-b50b-4860-80cb-9bc9728d6160",
    "mobile": "13800000001",
    "nickname": "小仙女",
    "constellation": "白羊座",
    "starlight": 0
  }
}
```

### 1.5 当前用户
- `GET /api/auth/me`
- Header: `Authorization: Bearer <token>`

Response
```json
{
  "code": 200,
  "message": "成功获取用户信息",
  "data": {
    "userId": 1001,
    "uid": "fc818135-b50b-4860-80cb-9bc9728d6160",
    "mobile": "13800000001",
    "nickname": "小仙女",
    "constellation": "白羊座",
    "starlight": 30
  }
}
```

### 1.6 登出
- `POST /api/auth/logout`
- Header: `Authorization: Bearer <token>`

Response
```json
{
  "code": 200,
  "message": "登出成功"
}
```

---

## 2) 首页

### 2.1 首页聚合数据
- `GET /api/home/overview`
- Header: `Authorization: Bearer <token>`

Response
```json
{
  "code": 200,
  "data": {
    "welcome": "欢迎回来，白羊座小仙女",
    "constellation": "白羊座",
    "todayFortune": {
      "constellation": "白羊座",
      "date": "2026-04-23",
      "loveScore": 88,
      "careerScore": 85,
      "moneyScore": 79,
      "healthScore": 92,
      "luckyColor": "粉色",
      "luckyNumber": 17,
      "advice": "保持积极心态，好运就在眼前。"
    },
    "checkIn": {
      "serverDate": "2026-04-23",
      "checkedIn": false,
      "streakDays": 3
    },
    "diaryCount": 12,
    "petQuickCard": {
      "petId": 1,
      "petName": "白羊座-123",
      "petType": "白羊座",
      "level": 2,
      "experience": 145,
      "moodValue": 90,
      "energyValue": 82,
      "status": "满足",
      "lastFedAt": "2026-04-23T09:10:00",
      "lastStrokedAt": "2026-04-23T10:10:00"
    }
  }
}
```

---

## 3) 签到

### 3.1 今日签到状态
- `GET /api/check-ins/today`
- Header: `Authorization: Bearer <token>`

Response
```json
{
  "code": 200,
  "data": {
    "serverDate": "2026-04-23",
    "checkedIn": false,
    "streakDays": 3
  }
}
```

### 3.2 执行签到
- `POST /api/check-ins`
- Header: `Authorization: Bearer <token>`

Response
```json
{
  "code": 200,
  "message": "签到成功",
  "data": {
    "checkInDate": "2026-04-23",
    "streakDays": 4,
    "starlightReward": 14,
    "growthReward": 20
  }
}
```

### 3.3 月签到日历
- `GET /api/check-ins/calendar?month=2026-04`
- Header: `Authorization: Bearer <token>`

Response
```json
{
  "code": 200,
  "data": {
    "month": "2026-04",
    "dates": ["2026-04-01", "2026-04-02", "2026-04-03"]
  }
}
```

---

## 4) 玩具

### 4.1 初始化玩具
- `POST /api/pets/init`
- Header: `Authorization: Bearer <token>`

Response
```json
{
  "code": 200,
  "message": "玩具初始化成功",
  "data": {
    "id": 1,
    "userId": 1001,
    "petName": "白羊座-123",
    "petType": "白羊座",
    "level": 1,
    "experience": 0,
    "moodValue": 100,
    "energyValue": 100,
    "lastFedAt": null,
    "lastStrokedAt": null,
    "createdAt": "2026-04-23T10:00:00",
    "updatedAt": "2026-04-23T10:00:00"
  }
}
```

### 4.2 我的玩具状态
- `GET /api/pets/me`
- Header: `Authorization: Bearer <token>`

### 4.3 喂食
- `POST /api/pets/feed`
- Header: `Authorization: Bearer <token>`

### 4.4 抚摸
- `POST /api/pets/stroke`
- Header: `Authorization: Bearer <token>`

### 4.5 改名
- `PUT /api/pets/name`
- Header: `Authorization: Bearer <token>`

Request
```json
{
  "name": "软糖"
}
```

### 4.6 成长路线
- `GET /api/pets/growth-roadmap`
- Header: `Authorization: Bearer <token>`

Response
```json
{
  "code": 200,
  "data": {
    "currentLevel": 6,
    "stages": [
      { "stage": 1, "name": "幼年期", "requiredLevel": 1, "unlocked": true },
      { "stage": 2, "name": "青年期", "requiredLevel": 5, "unlocked": true },
      { "stage": 3, "name": "完全体", "requiredLevel": 10, "unlocked": false }
    ]
  }
}
```

---

## 5) 情绪日记

### 5.1 新增日记
- `POST /api/diaries`
- Header: `Authorization: Bearer <token>`

Request
```json
{
  "moodLevel": 4,
  "moodTag": "疲惫",
  "content": "今天有点累，但被治愈了",
  "isPublic": false
}
```

Response
```json
{
  "code": 200,
  "message": "记录成功",
  "reward": {
    "starlight": 5,
    "growth": 8
  },
  "data": {
    "id": 11,
    "userId": 1001,
    "moodLevel": 4,
    "moodTag": "疲惫",
    "content": "今天有点累，但被治愈了",
    "isPublic": false,
    "createdAt": "2026-04-23T12:00:00",
    "updatedAt": "2026-04-23T12:00:00"
  }
}
```

### 5.2 日记列表（分页）
- `GET /api/diaries?page=0&size=10`
- Header: `Authorization: Bearer <token>`

### 5.3 更新日记
- `PUT /api/diaries/{diaryId}`
- Header: `Authorization: Bearer <token>`

Request
```json
{
  "moodLevel": 5,
  "moodTag": "开心",
  "content": "今天超开心",
  "isPublic": true
}
```

### 5.4 删除日记
- `DELETE /api/diaries/{diaryId}`
- Header: `Authorization: Bearer <token>`

### 5.5 月报
- `GET /api/diaries/reports/monthly?month=2026-04`
- Header: `Authorization: Bearer <token>`

---

## 6) 星座馆

### 6.1 星座列表
- `GET /api/constellations`
- Header: `Authorization: Bearer <token>`

### 6.2 星座详情
- `GET /api/constellations/{name}`
- Header: `Authorization: Bearer <token>`

### 6.3 按日期算星座
- `GET /api/constellations/by-date?date=03-21`
- Header: `Authorization: Bearer <token>`

### 6.4 今日运势
- `GET /api/constellations/fortune/today?name=白羊座`
- Header: `Authorization: Bearer <token>`

- 不传 `name` 时，后端用当前登录用户的星座

---

## 7) 我的

### 7.1 我的信息 + 统计
- `GET /api/profile/me`
- Header: `Authorization: Bearer <token>`

Response
```json
{
  "code": 200,
  "data": {
    "user": {
      "id": 1001,
      "uid": "fc818135-b50b-4860-80cb-9bc9728d6160",
      "mobile": "13800000001",
      "nickname": "小仙女",
      "avatarUrl": null,
      "gender": 2,
      "birthDate": "2000-05-20",
      "constellation": "白羊座",
      "bio": "今天也要被温柔对待",
      "status": 1,
      "version": 0,
      "starlight": 60,
      "createdAt": "2026-04-23T10:00:00",
      "updatedAt": "2026-04-23T12:10:00",
      "deletedAt": null,
      "authorities": [{ "authority": "ROLE_USER" }],
      "password": "13800000001",
      "username": "13800000001",
      "enabled": true,
      "accountNonExpired": true,
      "credentialsNonExpired": true,
      "accountNonLocked": true
    },
    "stats": {
      "totalCheckInDays": 8,
      "totalDiaryCount": 15
    }
  }
}
```

### 7.2 更新我的资料
- `PUT /api/profile/me`
- Header: `Authorization: Bearer <token>`

Request
```json
{
  "nickname": "星光少女",
  "gender": 2,
  "birthDate": "2000-05-20",
  "constellation": "金牛座",
  "bio": "今天也要被温柔对待",
  "avatarUrl": "https://cdn.xxx/avatar.jpg"
}
```

---

## 8) 充值

### 8.1 充值
- `POST /api/recharge/topup`
- Header: `Authorization: Bearer <token>`

Request
```json
{
  "amountYuan": 30
}
```

Response
```json
{
  "code": 200,
  "message": "充值成功",
  "data": {
    "amountYuan": 30,
    "starlightAdded": 300,
    "currentBalance": 520,
    "orderNo": "RCH-uuid"
  }
}
```

### 8.2 充值/星光流水
- `GET /api/recharge/records`
- Header: `Authorization: Bearer <token>`

---

## 9) 常用错误响应

### 401 未登录
```json
{
  "timestamp": "2026-04-23T12:00:00.000+08:00",
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/xxx"
}
```

### 400 参数或业务错误
```json
{
  "code": 400,
  "message": "验证码无效或已过期"
}
```

### 403 无权限
```json
{
  "code": 403,
  "message": "无权操作该日记"
}
```

