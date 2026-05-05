-- ========== 星座情绪陪伴APP - 数据库初始化脚本 ==========
-- 执行环境: MySQL 8.0+
-- 字符集: UTF-8MB4

CREATE DATABASE IF NOT EXISTS constellation_emotion
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE constellation_emotion;

-- ========== 核心用户相关表 ==========

-- 用户主表
CREATE TABLE IF NOT EXISTS m_user (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  uid VARCHAR(32) NOT NULL UNIQUE COMMENT '用户唯一ID',
  mobile VARCHAR(20) NOT NULL UNIQUE COMMENT '手机号（主号）',
  nickname VARCHAR(64) COMMENT '昵称',
  avatar_url VARCHAR(255) COMMENT '头像URL',
  gender TINYINT COMMENT '性别: 0-保密, 1-男, 2-女',
  birth_date DATE COMMENT '出生日期',
  constellation VARCHAR(20) COMMENT '星座',
  bio TEXT COMMENT '个人简介',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-正常',
  version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted_at TIMESTAMP NULL COMMENT '删除时间（软删除）',
  INDEX idx_mobile (mobile),
  INDEX idx_uid (uid),
  INDEX idx_created_at (created_at)
) ENGINE=InnoDB AUTO_INCREMENT=1000 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='用户主表';

-- 用户认证表（支持多种登录方式扩展）
CREATE TABLE IF NOT EXISTS t_user_auth (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL COMMENT '用户ID',
  auth_type VARCHAR(32) NOT NULL COMMENT '认证方式: mobile, email, wechat, qq等',
  auth_key VARCHAR(128) NOT NULL COMMENT '认证标识: 手机号/邮箱/第三方ID等',
  password_hash VARCHAR(255) COMMENT '密码哈希值（仅用于email类型）',
  is_primary BOOLEAN DEFAULT FALSE COMMENT '是否主认证方式',
  verified BOOLEAN DEFAULT FALSE COMMENT '是否已验证',
  verified_at TIMESTAMP NULL COMMENT '验证时间',
  version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_auth_type_key (auth_type, auth_key),
  KEY idx_user_id (user_id),
  FOREIGN KEY (user_id) REFERENCES m_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='用户认证方式表';

-- 短信验证码表
CREATE TABLE IF NOT EXISTS t_sms_code (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  mobile VARCHAR(20) NOT NULL COMMENT '手机号',
  code VARCHAR(10) NOT NULL COMMENT '验证码',
  code_type VARCHAR(32) NOT NULL COMMENT '验证码类型: register, login, reset_password等',
  is_used BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否已使用',
  used_at TIMESTAMP NULL COMMENT '使用时间',
  ip_address VARCHAR(50) COMMENT '请求IP',
  expire_time TIMESTAMP NOT NULL COMMENT '过期时间',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  KEY idx_mobile_code_type (mobile, code_type),
  KEY idx_expire_time (expire_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='短信验证码表（不使用乐观锁）';

-- 登录日志表
CREATE TABLE IF NOT EXISTS t_login_log (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL COMMENT '用户ID',
  ip_address VARCHAR(50) COMMENT '登录IP',
  user_agent VARCHAR(500) COMMENT '浏览器/客户端信息',
  login_type VARCHAR(32) COMMENT '登录方式: web, mobile_app, wechat等',
  login_status TINYINT NOT NULL DEFAULT 1 COMMENT '登录状态: 1-成功, 0-失败',
  failure_reason VARCHAR(255) COMMENT '失败原因',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  KEY idx_user_id (user_id),
  KEY idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='登录日志表（仅插入，不更新）';

-- ========== 虚拟养成相关表 ==========

-- 用户玩具表
CREATE TABLE IF NOT EXISTS t_user_pet (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL COMMENT '用户ID',
  pet_name VARCHAR(64) NOT NULL COMMENT '玩具名称',
  pet_type VARCHAR(32) NOT NULL COMMENT '玩具类型（对应星座）',
  level TINYINT NOT NULL DEFAULT 1 COMMENT '成长阶段: 1-幼年, 2-青年, 3-完全体',
  experience INT NOT NULL DEFAULT 0 COMMENT '经验值',
  mood_value INT NOT NULL DEFAULT 100 COMMENT '心情值(0-100)',
  energy_value INT NOT NULL DEFAULT 100 COMMENT '能量值(0-100)',
  last_fed_at TIMESTAMP NULL COMMENT '上次喂食时间',
  last_stroked_at TIMESTAMP NULL COMMENT '上次抚摸时间',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_user_id (user_id),
  FOREIGN KEY (user_id) REFERENCES m_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='用户虚拟宠物表';

-- 玩具互动日志表
CREATE TABLE IF NOT EXISTS t_pet_interaction (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  pet_id BIGINT NOT NULL COMMENT '宠物ID',
  interaction_type VARCHAR(32) NOT NULL COMMENT '互动类型: stroke(抚摸), feed(喂食), play(玩耍)等',
  experience_gained INT COMMENT '获得的经验值',
  mood_change INT COMMENT '心情值变化',
  energy_change INT COMMENT '能量值变化',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  KEY idx_pet_id (pet_id),
  KEY idx_created_at (created_at),
  FOREIGN KEY (pet_id) REFERENCES t_user_pet(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='宠物互动日志表';

-- 每日签到表（防重复签到：user_id + check_in_date 唯一）
CREATE TABLE IF NOT EXISTS t_daily_check_in (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL COMMENT '用户ID',
  check_in_date DATE NOT NULL COMMENT '服务端签到日期',
  streak_days INT NOT NULL COMMENT '连续签到天数',
  starlight_reward INT NOT NULL COMMENT '星光奖励',
  growth_reward INT NOT NULL COMMENT '成长奖励',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_check_in_date (user_id, check_in_date),
  KEY idx_user_check_in (user_id, check_in_date),
  FOREIGN KEY (user_id) REFERENCES m_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='每日签到记录';

-- 星光流水表（充值/签到/任务奖励）
CREATE TABLE IF NOT EXISTS t_starlight_txn (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL COMMENT '用户ID',
  change_amount INT NOT NULL COMMENT '变动值，正数=收入，负数=支出',
  balance_after INT NOT NULL COMMENT '变动后余额',
  biz_type VARCHAR(32) NOT NULL COMMENT '业务类型: CHECK_IN/EMOTION_DIARY/RECHARGE等',
  biz_ref VARCHAR(64) COMMENT '业务单号或关联ID',
  remark VARCHAR(255) COMMENT '备注',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  KEY idx_txn_user_created (user_id, created_at),
  FOREIGN KEY (user_id) REFERENCES m_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='星光值流水表';

-- ========== 情绪日记相关表 ==========

-- 情绪日记表
CREATE TABLE IF NOT EXISTS t_emotion_diary (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL COMMENT '用户ID',
  diary_date DATE NOT NULL COMMENT '日记日期',
  content TEXT NOT NULL COMMENT '日记内容',
  mood_tags VARCHAR(255) COMMENT '情绪标签(JSON格式)',
  weather VARCHAR(32) COMMENT '天气',
  location VARCHAR(128) COMMENT '位置',
  attachments VARCHAR(500) COMMENT '附件(图片等)',
  privacy_level TINYINT DEFAULT 1 COMMENT '隐私级别: 0-公开, 1-仅自己, 2-朋友可见',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_user_id (user_id),
  KEY idx_diary_date (diary_date),
  UNIQUE KEY uk_user_diary_date (user_id, diary_date),
  FOREIGN KEY (user_id) REFERENCES m_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='情绪日记表';

-- 情绪统计表（周报）
CREATE TABLE IF NOT EXISTS t_emotion_weekly_report (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL COMMENT '用户ID',
  week_start_date DATE NOT NULL COMMENT '周开始日期',
  week_end_date DATE NOT NULL COMMENT '周结束日期',
  emotion_summary JSON COMMENT '情绪汇总(JSON)',
  mood_distribution VARCHAR(500) COMMENT '心情分布',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  KEY idx_user_id (user_id),
  KEY idx_week_start_date (week_start_date),
  UNIQUE KEY uk_user_week (user_id, week_start_date),
  FOREIGN KEY (user_id) REFERENCES m_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='情绪周报表';

-- ========== 星座系统相关表 ==========

-- 星座信息表
CREATE TABLE IF NOT EXISTS t_constellation (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(32) NOT NULL UNIQUE COMMENT '星座名称',
  english_name VARCHAR(32) UNIQUE COMMENT '英文名',
  date_range VARCHAR(64) COMMENT '日期范围',
  symbol VARCHAR(50) COMMENT '符号',
  element VARCHAR(32) COMMENT '元素(火/土/风/水)',
  ruler_planet VARCHAR(32) COMMENT '统治行星',
  lucky_color VARCHAR(32) COMMENT '幸运色',
  lucky_number INT COMMENT '幸运数字',
  description TEXT COMMENT '星座描述',
  image_url VARCHAR(255) COMMENT '图片URL',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='星座信息表';

-- 星座运势表
CREATE TABLE IF NOT EXISTS t_constellation_fortune (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  constellation_id BIGINT NOT NULL COMMENT '星座ID',
  fortune_date DATE NOT NULL COMMENT '运势日期',
  fortune_type VARCHAR(32) NOT NULL COMMENT '运势类型: daily, weekly, monthly',
  love_score INT COMMENT '爱情运势(0-100)',
  career_score INT COMMENT '事业运势(0-100)',
  wealth_score INT COMMENT '财运(0-100)',
  health_score INT COMMENT '健康(0-100)',
  lucky_suggestion TEXT COMMENT '幸运建议',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  KEY idx_constellation_date (constellation_id, fortune_date),
  UNIQUE KEY uk_constellation_date_type (constellation_id, fortune_date, fortune_type),
  FOREIGN KEY (constellation_id) REFERENCES t_constellation(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='星座运势表';

-- ========== 支付系统相关表 ==========

-- 虚拟货币账户表
CREATE TABLE IF NOT EXISTS t_currency_account (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL UNIQUE COMMENT '用户ID',
  starlight_balance BIGINT NOT NULL DEFAULT 0 COMMENT '星光值余额',
  version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES m_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='虚拟货币账户表';

-- 充值记录表
CREATE TABLE IF NOT EXISTS t_recharge_record (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL COMMENT '用户ID',
  recharge_amount INT NOT NULL COMMENT '充值金额(分)',
  starlight_amount INT NOT NULL COMMENT '获得星光值',
  payment_method VARCHAR(32) NOT NULL COMMENT '支付方式: alipay, wechat, card等',
  order_no VARCHAR(64) NOT NULL UNIQUE COMMENT '订单号',
  transaction_id VARCHAR(128) COMMENT '第三方交易ID',
  status TINYINT DEFAULT 0 COMMENT '状态: 0-待支付, 1-成功, 2-失败',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_user_id (user_id),
  KEY idx_order_no (order_no),
  FOREIGN KEY (user_id) REFERENCES m_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='充值记录表';

-- ========== 硬件交互相关表 ==========

-- 蓝牙设备表
CREATE TABLE IF NOT EXISTS t_bluetooth_device (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL COMMENT '用户ID',
  device_mac VARCHAR(64) NOT NULL COMMENT '设备MAC地址',
  device_name VARCHAR(128) NOT NULL COMMENT '设备名称',
  device_type VARCHAR(32) COMMENT '设备类型(玩具类型)',
  firmware_version VARCHAR(32) COMMENT '固件版本',
  last_connected_at TIMESTAMP NULL COMMENT '最后连接时间',
  status TINYINT DEFAULT 0 COMMENT '状态: 0-未配对, 1-已连接, 2-离线',
  bind_time TIMESTAMP NULL COMMENT '绑定时间',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_user_id (user_id),
  KEY idx_device_mac (device_mac),
  FOREIGN KEY (user_id) REFERENCES m_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='蓝牙设备表';

-- 设备通信日志表
CREATE TABLE IF NOT EXISTS t_device_communication_log (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  device_id BIGINT NOT NULL COMMENT '设备ID',
  command_type VARCHAR(32) COMMENT '命令类型',
  request_data JSON COMMENT '请求数据',
  response_data JSON COMMENT '响应数据',
  status TINYINT DEFAULT 1 COMMENT '状态: 1-成功, 0-失败',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  KEY idx_device_id (device_id),
  KEY idx_created_at (created_at),
  FOREIGN KEY (device_id) REFERENCES t_bluetooth_device(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='设备通信日志表';

-- ========== 初始数据 ==========

-- 插入12个星座信息
INSERT INTO t_constellation (name, english_name, date_range, symbol, element, ruler_planet, lucky_color, lucky_number, description) VALUES
('白羊座', 'Aries', '3.21-4.19', '♈', '火', '火星', '红色', 6, '热情勇敢，充满动力'),
('金牛座', 'Taurus', '4.20-5.20', '♉', '土', '金星', '绿色', 6, '稳定务实，脚踏实地'),
('双子座', 'Gemini', '5.21-6.20', '♊', '风', '水星', '黄色', 5, '聪慧好奇，善于沟通'),
('巨蟹座', 'Cancer', '6.21-7.22', '♋', '水', '月亮', '银色', 2, '温柔体贴，家庭第一'),
('狮子座', 'Leo', '7.23-8.22', '♌', '火', '太阳', '金色', 1, '自信大气，领导魅力'),
('处女座', 'Virgo', '8.23-9.22', '♍', '土', '水星', '绿色', 4, '严谨细致，完美主义'),
('天秤座', 'Libra', '9.23-10.22', '♎', '风', '金星', '蓝色', 6, '优雅平和，追求平衡'),
('天蝎座', 'Scorpio', '10.23-11.21', '♏', '水', '冥王星', '紫色', 8, '神秘专注，深情执着'),
('射手座', 'Sagittarius', '11.22-12.21', '♐', '火', '木星', '紫色', 9, '乐观开朗，冒险精神'),
('摩羯座', 'Capricorn', '12.22-1.19', '♑', '土', '土星', '棕色', 8, '沉稳内敛，事业心强'),
('水瓶座', 'Aquarius', '1.20-2.18', '♒', '风', '天王星', '蓝色', 4, '独立创新，理性前卫'),
('双鱼座', 'Pisces', '2.19-3.20', '♓', '水', '海王星', '绿色', 7, '温柔梦幻，富有想象');

-- ========== 索引优化 ==========
-- 所有外键索引已在表定义中创建
-- 所有查询索引已在表定义中创建

-- ========== 完成 ==========
COMMIT;
