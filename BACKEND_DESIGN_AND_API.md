# 星座情绪抚慰玩具APP 后端设计与接口文档

## 1. 技术架构
- 后端框架：Spring Boot 3.3 + Spring Security + Spring Data JPA
- 数据库：MySQL 8（UTF8MB4）
- 认证：手机号 + 短信验证码 + JWT
- 缓存（可选）：Redis（后续可接入验证码限流、运势缓存）
- API 风格：REST + JSON（统一返回 `code/message/data`）

## 2. 领域模块
- 账户认证：注册、登录、验证码、登录日志
- 首页聚合：今日运势、签到状态、玩具快捷信息
- 玩具养成：初始化、喂食、抚摸、改名、成长阶段
- 情绪日记：记录、分页、编辑、删除、月报
- 星座馆：12星座信息、日期推导、每日运势
- 我的中心：资料维护、统计
- 充值系统：模拟充值（星光值）、流水记录

## 3. 数据表（核心）
- `m_user` 用户主表
- `t_user_auth` 登录方式表
- `t_sms_code` 短信验证码表
- `t_login_log` 登录日志
- `t_user_pet` 用户玩具
- `t_emotion_diary` 情绪日记
- `t_constellation` 星座配置
- `t_daily_check_in` 每日签到（`user_id + check_in_date` 唯一）
- `t_starlight_txn` 星光流水（签到/日记/充值）

## 4. 签到与反作弊策略
- 仅用服务端日期 `LocalDate.now()` 判定“今天”
- 唯一约束 `uk_user_check_in_date(user_id, check_in_date)` 防重复签到
- 连签计算基于数据库历史连续日期，不依赖客户端时间

## 5. 已实现接口

## 5.1 认证模块 `/api/auth`
### POST `/request-register-code`
- body: `{ "mobile": "13800000001" }`
- 说明：发送注册验证码

### POST `/request-login-code`
- body: `{ "mobile": "13800000001" }`
- 说明：发送登录验证码

### POST `/register`
- body:
```json
{
  "mobile": "13800000001",
  "smsCode": "123456",
  "nickname": "小仙女",
  "constellation": "白羊座"
}
```

### POST `/login`
- body:
```json
{
  "mobile": "13800000001",
  "smsCode": "123456"
}
```
- 返回：`token` + 用户信息

### GET `/me`
- header: `Authorization: Bearer <token>`
- 说明：获取当前登录用户

---

## 5.2 首页模块 `/api/home`
### GET `/overview`
- 说明：返回首页聚合信息（欢迎语、运势、签到状态、玩具快捷卡）

---

## 5.3 签到模块 `/api/check-ins`
### GET `/today`
- 说明：获取今日签到状态

### POST `/`
- 说明：执行今日签到，发放星光和成长奖励

### GET `/calendar?month=2026-04`
- 说明：获取某月签到日期列表

---

## 5.4 玩具模块 `/api/pets`
### POST `/init`
- 说明：初始化玩具（按用户星座）

### GET `/me`
- 说明：获取我的玩具状态

### POST `/feed`
- 说明：喂食（心情/能量/经验变化）

### POST `/stroke`
- 说明：抚摸互动

### PUT `/name`
- body: `{ "name": "我的小熊" }`

### GET `/growth-roadmap`
- 说明：返回成长三阶段解锁状态

---

## 5.5 情绪日记模块 `/api/diaries`
### POST `/`
- body:
```json
{
  "moodLevel": 4,
  "moodTag": "疲惫",
  "content": "今天有点累，但被治愈了",
  "isPublic": false
}
```
- 说明：记录后发放星光+成长奖励

### GET `/?page=0&size=10`
- 说明：分页查询我的日记

### PUT `/{diaryId}`
- 说明：更新日记（仅本人）

### DELETE `/{diaryId}`
- 说明：删除日记（仅本人）

### GET `/reports/monthly?month=2026-04`
- 说明：月度情绪统计

---

## 5.6 星座馆模块 `/api/constellations`
### GET `/`
- 说明：获取全部星座

### GET `/{name}`
- 说明：星座详情

### GET `/by-date?date=03-21`
- 说明：根据月日推导星座

### GET `/fortune/today?name=白羊座`
- 说明：获取当日运势；`name` 省略时默认当前用户星座

---

## 5.7 我的中心 `/api/profile`
### GET `/me`
- 说明：用户信息 + 统计（累计签到、日记条数）

### PUT `/me`
- body:
```json
{
  "nickname": "星光少女",
  "gender": 2,
  "birthDate": "2000-05-20",
  "constellation": "金牛座",
  "bio": "今天也要被温柔对待",
  "avatarUrl": "https://..."
}
```

---

## 5.8 充值模块 `/api/recharge`
### POST `/topup`
- body: `{ "amountYuan": 30 }`
- 说明：模拟充值，按 `1元 = 10星光`

### GET `/records`
- 说明：最近20条星光流水

## 6. 典型联调顺序
1. 注册验证码 -> 注册 -> 登录拿Token
2. `POST /api/pets/init` 初始化玩具
3. `GET /api/home/overview` 渲染首页
4. `POST /api/check-ins` 签到
5. `POST /api/diaries` 记录情绪
6. `GET /api/profile/me` 查看累计数据

