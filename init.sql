-- ============================================================
-- 链信多平台智能系统 - 数据库初始化脚本
-- 数据库: lx_cross (MySQL 8.0)
-- ============================================================

CREATE DATABASE IF NOT EXISTS lx_cross
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE lx_cross;

-- ============================================================
-- 一、核心系统表
-- ============================================================

-- 1. 系统用户表
CREATE TABLE sys_user (
  id            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  username      VARCHAR(64)   NOT NULL COMMENT '用户名',
  password      VARCHAR(256)  NOT NULL COMMENT '密码（加密存储）',
  phone         VARCHAR(20)   DEFAULT NULL COMMENT '手机号',
  email         VARCHAR(128)  DEFAULT NULL COMMENT '邮箱',
  real_name     VARCHAR(64)   DEFAULT NULL COMMENT '真实姓名',
  nickname      VARCHAR(64)   DEFAULT NULL COMMENT '昵称',
  avatar        VARCHAR(512)  DEFAULT NULL COMMENT '头像URL',
  gender        TINYINT       DEFAULT 0 COMMENT '性别: 0未知 1男 2女',
  user_type     VARCHAR(32)   NOT NULL DEFAULT 'PERSONAL' COMMENT '用户类型: PERSONAL个人 ENTERPRISE企业',
  enterprise_name VARCHAR(256) DEFAULT NULL COMMENT '企业名称',
  business_license VARCHAR(512) DEFAULT NULL COMMENT '营业执照URL',
  id_card       VARCHAR(32)   DEFAULT NULL COMMENT '身份证号',
  status        TINYINT       NOT NULL DEFAULT 1 COMMENT '状态: 0冻结 1正常 2待审核',
  login_errors  INT           DEFAULT 0 COMMENT '连续登录失败次数',
  locked_until  DATETIME      DEFAULT NULL COMMENT '锁定截止时间',
  last_login_ip VARCHAR(64)   DEFAULT NULL COMMENT '最后登录IP',
  last_login_time DATETIME    DEFAULT NULL COMMENT '最后登录时间',
  create_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted       TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
  PRIMARY KEY (id),
  UNIQUE KEY uk_username (username),
  UNIQUE KEY uk_phone (phone),
  UNIQUE KEY uk_email (email),
  KEY idx_status (status),
  KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';


-- 2. 验证码表
CREATE TABLE sys_verify_code (
  id            BIGINT        NOT NULL AUTO_INCREMENT COMMENT 'ID',
  target        VARCHAR(128)  NOT NULL COMMENT '目标（手机号/邮箱）',
  code          VARCHAR(16)   NOT NULL COMMENT '验证码',
  type          VARCHAR(32)   NOT NULL COMMENT '类型: REGISTER LOGIN RESET_PASSWORD',
  channel       VARCHAR(16)   NOT NULL COMMENT '渠道: SMS EMAIL',
  used          TINYINT       NOT NULL DEFAULT 0 COMMENT '是否已使用: 0未使用 1已使用',
  expire_time   DATETIME      NOT NULL COMMENT '过期时间',
  create_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_target_type (target, type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='验证码表';


-- 3. 用户设备表
CREATE TABLE sys_user_device (
  id            BIGINT        NOT NULL AUTO_INCREMENT COMMENT 'ID',
  user_id       BIGINT        NOT NULL COMMENT '用户ID',
  device_info   VARCHAR(512)  DEFAULT NULL COMMENT '设备信息',
  ip            VARCHAR(64)   DEFAULT NULL COMMENT 'IP地址',
  login_time    DATETIME      DEFAULT NULL COMMENT '登录时间',
  status        TINYINT       NOT NULL DEFAULT 1 COMMENT '状态: 0异常 1正常',
  create_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户设备表';


-- 4. 角色表
CREATE TABLE sys_role (
  id            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  role_name     VARCHAR(64)   NOT NULL COMMENT '角色名称',
  role_key      VARCHAR(64)   NOT NULL COMMENT '角色标识',
  role_sort     INT           DEFAULT 0 COMMENT '排序',
  status        TINYINT       NOT NULL DEFAULT 1 COMMENT '状态: 0停用 1启用',
  remark        VARCHAR(256)  DEFAULT NULL COMMENT '备注',
  create_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted       TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (id),
  UNIQUE KEY uk_role_key (role_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';


-- 5. 用户角色关联表
CREATE TABLE sys_user_role (
  user_id       BIGINT        NOT NULL COMMENT '用户ID',
  role_id       BIGINT        NOT NULL COMMENT '角色ID',
  PRIMARY KEY (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';


-- 6. 菜单表
CREATE TABLE sys_menu (
  id            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  parent_id     BIGINT        DEFAULT 0 COMMENT '父菜单ID',
  menu_name     VARCHAR(64)   NOT NULL COMMENT '菜单名称',
  menu_type     CHAR(1)       NOT NULL DEFAULT 'M' COMMENT '菜单类型: M目录 C菜单 B按钮',
  path          VARCHAR(256)  DEFAULT NULL COMMENT '路由地址',
  component     VARCHAR(256)  DEFAULT NULL COMMENT '组件路径',
  perms         VARCHAR(128)  DEFAULT NULL COMMENT '权限标识',
  icon          VARCHAR(64)   DEFAULT NULL COMMENT '图标',
  sort          INT           DEFAULT 0 COMMENT '排序',
  visible       TINYINT       DEFAULT 1 COMMENT '是否显示',
  status        TINYINT       DEFAULT 1 COMMENT '状态',
  create_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';


-- 7. 角色菜单关联表
CREATE TABLE sys_role_menu (
  role_id       BIGINT        NOT NULL COMMENT '角色ID',
  menu_id       BIGINT        NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (role_id, menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';


-- 8. 登录日志表
CREATE TABLE sys_login_log (
  id            BIGINT        NOT NULL AUTO_INCREMENT COMMENT 'ID',
  user_id       BIGINT        DEFAULT NULL COMMENT '用户ID',
  username      VARCHAR(64)   DEFAULT NULL COMMENT '用户名',
  ip            VARCHAR(64)   DEFAULT NULL COMMENT '登录IP',
  location      VARCHAR(128)  DEFAULT NULL COMMENT '登录地点',
  device        VARCHAR(256)  DEFAULT NULL COMMENT '设备信息',
  status        TINYINT       NOT NULL COMMENT '登录状态: 0失败 1成功',
  fail_reason   VARCHAR(256)  DEFAULT NULL COMMENT '失败原因',
  create_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
  PRIMARY KEY (id),
  KEY idx_user_id (user_id),
  KEY idx_create_time (create_time),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';


-- 9. 操作日志表
CREATE TABLE sys_oper_log (
  id            BIGINT        NOT NULL AUTO_INCREMENT COMMENT 'ID',
  user_id       BIGINT        DEFAULT NULL COMMENT '操作人ID',
  username      VARCHAR(64)   DEFAULT NULL COMMENT '操作人用户名',
  module        VARCHAR(64)   DEFAULT NULL COMMENT '操作模块',
  action        VARCHAR(128)  DEFAULT NULL COMMENT '操作类型',
  target        VARCHAR(256)  DEFAULT NULL COMMENT '操作对象',
  target_id     BIGINT        DEFAULT NULL COMMENT '操作对象ID',
  request_method VARCHAR(16)  DEFAULT NULL COMMENT '请求方式',
  request_url   VARCHAR(512)  DEFAULT NULL COMMENT '请求URL',
  request_param TEXT          DEFAULT NULL COMMENT '请求参数',
  result        TEXT          DEFAULT NULL COMMENT '操作结果',
  cost_time     BIGINT        DEFAULT NULL COMMENT '耗时(ms)',
  ip            VARCHAR(64)   DEFAULT NULL COMMENT 'IP',
  create_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (id),
  KEY idx_user_id (user_id),
  KEY idx_create_time (create_time),
  KEY idx_module (module)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';


-- 10. 文件表
CREATE TABLE sys_file (
  id            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '文件ID',
  user_id       BIGINT        NOT NULL COMMENT '上传用户ID',
  file_name     VARCHAR(256)  NOT NULL COMMENT '文件名',
  file_type     VARCHAR(32)   NOT NULL COMMENT '文件类型: IMAGE VIDEO DOCUMENT OTHER',
  file_ext      VARCHAR(16)   DEFAULT NULL COMMENT '文件扩展名',
  file_size     BIGINT        NOT NULL COMMENT '文件大小(字节)',
  file_path     VARCHAR(512)  NOT NULL COMMENT '文件存储路径',
  file_url      VARCHAR(512)  NOT NULL COMMENT '文件访问URL',
  platform      VARCHAR(32)   NOT NULL DEFAULT 'COMMON' COMMENT '所属平台: COMMON CODE VIDEO BIZ WEBSITE CERT',
  status        TINYINT       NOT NULL DEFAULT 1 COMMENT '状态: 0待审核 1正常 2违规 3已删除',
  audit_time    DATETIME      DEFAULT NULL COMMENT '审核时间',
  create_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_user_id (user_id),
  KEY idx_platform (platform),
  KEY idx_type (file_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件表';


-- ============================================================
-- 二、会员权限表
-- ============================================================

-- 11. 会员套餐表
CREATE TABLE member_package (
  id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '套餐ID',
  package_name    VARCHAR(128)  NOT NULL COMMENT '套餐名称',
  package_level   VARCHAR(32)   NOT NULL COMMENT '套餐等级: NORMAL普通 ADVANCED高级 ENTERPRISE企业',
  price           DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '价格',
  duration_days   INT           NOT NULL COMMENT '有效天数',
  storage_limit   BIGINT        DEFAULT NULL COMMENT '存储容量限制(字节)',
  max_users       INT           DEFAULT NULL COMMENT '最大用户数限制',
  permissions     JSON          DEFAULT NULL COMMENT '功能权限列表',
  status          TINYINT       NOT NULL DEFAULT 1 COMMENT '状态: 0停用 1启用',
  sort            INT           DEFAULT 0 COMMENT '排序',
  create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted         TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员套餐表';


-- 12. 用户会员表
CREATE TABLE user_member (
  id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT 'ID',
  user_id         BIGINT        NOT NULL COMMENT '用户ID',
  package_id      BIGINT        NOT NULL COMMENT '套餐ID',
  start_time      DATETIME      NOT NULL COMMENT '开始时间',
  expire_time     DATETIME      NOT NULL COMMENT '到期时间',
  status          TINYINT       NOT NULL DEFAULT 1 COMMENT '状态: 0已停用 1使用中 2已过期',
  auto_renew      TINYINT       DEFAULT 0 COMMENT '是否自动续费',
  create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_user_id (user_id),
  KEY idx_expire_time (expire_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户会员表';


-- 13. 会员消费记录表
CREATE TABLE member_consumption (
  id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT 'ID',
  user_id         BIGINT        NOT NULL COMMENT '用户ID',
  package_id      BIGINT        DEFAULT NULL COMMENT '套餐ID',
  amount          DECIMAL(10,2) NOT NULL COMMENT '消费金额',
  payment_method  VARCHAR(32)   DEFAULT NULL COMMENT '支付方式',
  trade_no        VARCHAR(128)  DEFAULT NULL COMMENT '交易流水号',
  status          TINYINT       NOT NULL DEFAULT 0 COMMENT '状态: 0待支付 1已支付 2已退款',
  create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_user_id (user_id),
  KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员消费记录表';


-- ============================================================
-- 三、API密钥表（各平台API服务共用）
-- ============================================================

-- 14. API密钥表
CREATE TABLE api_key (
  id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT 'ID',
  user_id         BIGINT        NOT NULL COMMENT '所属用户ID',
  platform        VARCHAR(32)   NOT NULL COMMENT '所属平台: CODE VIDEO BIZ WEBSITE CERT',
  app_key         VARCHAR(128)  NOT NULL COMMENT '密钥Key',
  app_secret      VARCHAR(256)  NOT NULL COMMENT '密钥Secret(加密存储)',
  key_name        VARCHAR(128)  DEFAULT NULL COMMENT '密钥名称',
  status          TINYINT       NOT NULL DEFAULT 1 COMMENT '状态: 0停用 1启用',
  expire_time     DATETIME      DEFAULT NULL COMMENT '过期时间',
  call_count      BIGINT        DEFAULT 0 COMMENT '累计调用次数',
  last_call_time  DATETIME      DEFAULT NULL COMMENT '最后调用时间',
  create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_app_key (app_key),
  KEY idx_user_id (user_id),
  KEY idx_platform (platform)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='API密钥表';


-- 15. API调用日志表
CREATE TABLE api_call_log (
  id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT 'ID',
  api_key_id      BIGINT        DEFAULT NULL COMMENT '密钥ID',
  user_id         BIGINT        DEFAULT NULL COMMENT '用户ID',
  platform        VARCHAR(32)   NOT NULL COMMENT '平台',
  api_path        VARCHAR(256)  NOT NULL COMMENT 'API路径',
  request_param   TEXT          DEFAULT NULL COMMENT '请求参数',
  response_code   INT           DEFAULT NULL COMMENT '响应状态码',
  cost_time       BIGINT        DEFAULT NULL COMMENT '耗时(ms)',
  ip              VARCHAR(64)   DEFAULT NULL COMMENT '调用IP',
  create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '调用时间',
  PRIMARY KEY (id),
  KEY idx_user_id (user_id),
  KEY idx_create_time (create_time),
  KEY idx_platform (platform)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='API调用日志表';


-- ============================================================
-- 四、代码安全加密平台
-- ============================================================

-- 16. 代码文件表
CREATE TABLE code_file (
  id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '文件ID',
  user_id         BIGINT        NOT NULL COMMENT '用户ID',
  file_name       VARCHAR(256)  NOT NULL COMMENT '文件名',
  file_size       BIGINT        NOT NULL COMMENT '文件大小(字节)',
  php_version     VARCHAR(16)   DEFAULT NULL COMMENT 'PHP版本',
  original_path   VARCHAR(512)  NOT NULL COMMENT '原始文件路径',
  encrypted_path  VARCHAR(512)  DEFAULT NULL COMMENT '加密后文件路径',
  encrypt_status  TINYINT       NOT NULL DEFAULT 0 COMMENT '加密状态: 0待加密 1加密中 2已完成 3失败',
  encrypt_alg     VARCHAR(32)   DEFAULT 'AES-256' COMMENT '加密算法',
  encrypt_time    DATETIME      DEFAULT NULL COMMENT '加密完成时间',
  download_key    VARCHAR(128)  DEFAULT NULL COMMENT '下载密钥',
  download_expire DATETIME      DEFAULT NULL COMMENT '下载链接过期时间',
  status          TINYINT       NOT NULL DEFAULT 1 COMMENT '状态: 0已删除 1正常',
  create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_user_id (user_id),
  KEY idx_encrypt_status (encrypt_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='代码文件表';


-- ============================================================
-- 五、视频转码托管平台
-- ============================================================

-- 17. 视频文件表
CREATE TABLE video_file (
  id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '视频ID',
  user_id         BIGINT        NOT NULL COMMENT '用户ID',
  file_name       VARCHAR(256)  NOT NULL COMMENT '视频名称',
  file_size       BIGINT        NOT NULL COMMENT '文件大小(字节)',
  duration        INT           DEFAULT NULL COMMENT '视频时长(秒)',
  original_format VARCHAR(16)   NOT NULL COMMENT '原始格式: MP4 AVI MOV FLV 等',
  original_path   VARCHAR(512)  NOT NULL COMMENT '原始文件路径',
  status          TINYINT       NOT NULL DEFAULT 0 COMMENT '状态: 0上传中 1待转码 2转码中 3已完成 4失败',
  create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_user_id (user_id),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频文件表';


-- 18. 视频转码记录表
CREATE TABLE video_transcode_record (
  id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT 'ID',
  video_id        BIGINT        NOT NULL COMMENT '视频ID',
  user_id         BIGINT        NOT NULL COMMENT '用户ID',
  target_format   VARCHAR(16)   NOT NULL COMMENT '目标格式',
  target_resolution VARCHAR(16)  NOT NULL COMMENT '目标分辨率: 360P 480P 720P 1080P 2K 4K',
  target_bitrate  VARCHAR(16)   DEFAULT NULL COMMENT '目标码率',
  output_path     VARCHAR(512)  DEFAULT NULL COMMENT '输出文件路径',
  output_size     BIGINT        DEFAULT NULL COMMENT '输出文件大小',
  status          TINYINT       NOT NULL DEFAULT 0 COMMENT '状态: 0排队中 1处理中 2已完成 3失败',
  fail_reason     VARCHAR(256)  DEFAULT NULL COMMENT '失败原因',
  cost_time       BIGINT        DEFAULT NULL COMMENT '转码耗时(秒)',
  create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  finish_time     DATETIME      DEFAULT NULL COMMENT '完成时间',
  PRIMARY KEY (id),
  KEY idx_video_id (video_id),
  KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频转码记录表';


-- ============================================================
-- 六、人工智能业务管理平台
-- ============================================================

-- 19. 合同表
CREATE TABLE biz_contract (
  id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '合同ID',
  contract_no     VARCHAR(64)   NOT NULL COMMENT '合同编号',
  contract_name   VARCHAR(256)  NOT NULL COMMENT '合同名称',
  contract_type   VARCHAR(32)   DEFAULT NULL COMMENT '合同类型',
  party_a         VARCHAR(256)  DEFAULT NULL COMMENT '甲方',
  party_b         VARCHAR(256)  DEFAULT NULL COMMENT '乙方',
  amount          DECIMAL(15,2) DEFAULT NULL COMMENT '合同金额',
  sign_date       DATE          DEFAULT NULL COMMENT '签订日期',
  start_date      DATE          DEFAULT NULL COMMENT '开始日期',
  end_date        DATE          DEFAULT NULL COMMENT '结束日期',
  status          TINYINT       NOT NULL DEFAULT 0 COMMENT '状态: 0草稿 1审批中 2已通过 3已驳回 4已作废',
  approval_level  INT           DEFAULT 1 COMMENT '审批层级: 1-5',
  current_level   INT           DEFAULT 0 COMMENT '当前审批层级',
  content         TEXT          DEFAULT NULL COMMENT '合同内容JSON',
  attachment_ids  VARCHAR(512)  DEFAULT NULL COMMENT '附件ID列表',
  create_by       BIGINT        NOT NULL COMMENT '创建人ID',
  create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted         TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (id),
  UNIQUE KEY uk_contract_no (contract_no),
  KEY idx_create_by (create_by),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合同表';


-- 20. 合同审批记录表
CREATE TABLE biz_contract_approval (
  id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT 'ID',
  contract_id     BIGINT        NOT NULL COMMENT '合同ID',
  approval_level  INT           NOT NULL COMMENT '审批层级',
  approver_id     BIGINT        NOT NULL COMMENT '审批人ID',
  status          TINYINT       NOT NULL DEFAULT 0 COMMENT '状态: 0待审批 1通过 2驳回',
  comment         VARCHAR(512)  DEFAULT NULL COMMENT '审批意见',
  create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  handle_time     DATETIME      DEFAULT NULL COMMENT '处理时间',
  PRIMARY KEY (id),
  KEY idx_contract_id (contract_id),
  KEY idx_approver_id (approver_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合同审批记录表';


-- 21. 业绩表
CREATE TABLE biz_performance (
  id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '业绩ID',
  user_id         BIGINT        NOT NULL COMMENT '所属用户ID',
  personnel_id    BIGINT        DEFAULT NULL COMMENT '关联人员ID',
  amount          DECIMAL(15,2) NOT NULL COMMENT '业绩金额',
  performance_date DATE         NOT NULL COMMENT '业绩日期',
  category        VARCHAR(64)   DEFAULT NULL COMMENT '业绩分类',
  description     VARCHAR(512)  DEFAULT NULL COMMENT '业绩描述',
  source          VARCHAR(32)   DEFAULT NULL COMMENT '来源: MANUAL手动 API接口',
  status          TINYINT       NOT NULL DEFAULT 1 COMMENT '状态: 0删除 1正常',
  create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_user_id (user_id),
  KEY idx_personnel_id (personnel_id),
  KEY idx_date (performance_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='业绩表';


-- 22. 人员表
CREATE TABLE biz_personnel (
  id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '人员ID',
  user_id         BIGINT        NOT NULL COMMENT '所属用户ID',
  name            VARCHAR(64)   NOT NULL COMMENT '姓名',
  employee_no     VARCHAR(64)   DEFAULT NULL COMMENT '工号',
  department      VARCHAR(128)  DEFAULT NULL COMMENT '部门',
  position        VARCHAR(128)  DEFAULT NULL COMMENT '岗位',
  phone           VARCHAR(20)   DEFAULT NULL COMMENT '手机号',
  email           VARCHAR(128)  DEFAULT NULL COMMENT '邮箱',
  join_date       DATE          DEFAULT NULL COMMENT '入职日期',
  status          TINYINT       NOT NULL DEFAULT 1 COMMENT '状态: 0离职 1在职',
  create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted         TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (id),
  KEY idx_user_id (user_id),
  KEY idx_department (department)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='人员表';


-- 23. 人员画像表（统计数据，非AI）
CREATE TABLE biz_personnel_portrait (
  id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT 'ID',
  personnel_id    BIGINT        NOT NULL COMMENT '人员ID',
  performance_rate DECIMAL(5,2) DEFAULT NULL COMMENT '业绩完成率(%)',
  total_amount    DECIMAL(15,2) DEFAULT 0 COMMENT '累计业绩金额',
  efficiency      DECIMAL(5,2)  DEFAULT NULL COMMENT '工作效率分',
  satisfaction    DECIMAL(5,2)  DEFAULT NULL COMMENT '客户满意度分',
  extra_metrics   JSON          DEFAULT NULL COMMENT '扩展指标JSON',
  stat_month      VARCHAR(7)    NOT NULL COMMENT '统计月份: 2026-06',
  create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_personnel_id (personnel_id),
  KEY idx_stat_month (stat_month)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='人员画像表';


-- ============================================================
-- 七、人工智能建站平台
-- ============================================================

-- 24. 网站主题表
CREATE TABLE website_theme (
  id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主题ID',
  theme_name      VARCHAR(128)  NOT NULL COMMENT '主题名称',
  industry        VARCHAR(64)   DEFAULT NULL COMMENT '适用行业',
  style           VARCHAR(64)   DEFAULT NULL COMMENT '风格: 简约 商务 科技 创意 等',
  color_scheme    VARCHAR(64)   DEFAULT NULL COMMENT '色系',
  thumbnail       VARCHAR(512)  DEFAULT NULL COMMENT '缩略图URL',
  description     VARCHAR(512)  DEFAULT NULL COMMENT '描述',
  config_json     JSON          NOT NULL COMMENT '主题配置JSON',
  is_preset       TINYINT       NOT NULL DEFAULT 0 COMMENT '是否预设: 0用户自定义 1系统预设',
  status          TINYINT       NOT NULL DEFAULT 1 COMMENT '状态: 0停用 1启用',
  sort            INT           DEFAULT 0 COMMENT '排序',
  create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_industry (industry),
  KEY idx_style (style)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='网站主题表';


-- 25. 网站表
CREATE TABLE website_site (
  id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '网站ID',
  user_id         BIGINT        NOT NULL COMMENT '所属用户ID',
  site_name       VARCHAR(256)  NOT NULL COMMENT '网站名称',
  domain          VARCHAR(256)  DEFAULT NULL COMMENT '域名',
  theme_id        BIGINT        DEFAULT NULL COMMENT '主题ID',
  status          TINYINT       NOT NULL DEFAULT 1 COMMENT '状态: 0停用 1启用 2草稿',
  publish_time    DATETIME      DEFAULT NULL COMMENT '发布时间',
  create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted         TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (id),
  KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='网站表';


-- 26. 网站页面表
CREATE TABLE website_page (
  id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '页面ID',
  site_id         BIGINT        NOT NULL COMMENT '网站ID',
  parent_id       BIGINT        DEFAULT 0 COMMENT '父页面ID',
  page_name       VARCHAR(256)  NOT NULL COMMENT '页面名称',
  slug            VARCHAR(256)  NOT NULL COMMENT '页面别名',
  content_json    JSON          DEFAULT NULL COMMENT '页面内容JSON（拖拽组件数据）',
  sort            INT           DEFAULT 0 COMMENT '排序',
  status          TINYINT       NOT NULL DEFAULT 1 COMMENT '状态: 0隐藏 1显示 2删除',
  create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_site_id (site_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='网站页面表';


-- 27. 网站文章表
CREATE TABLE website_article (
  id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '文章ID',
  site_id         BIGINT        NOT NULL COMMENT '网站ID',
  title           VARCHAR(256)  NOT NULL COMMENT '文章标题',
  summary         VARCHAR(512)  DEFAULT NULL COMMENT '文章摘要',
  content         LONGTEXT      NOT NULL COMMENT '文章内容(富文本)',
  cover_image     VARCHAR(512)  DEFAULT NULL COMMENT '封面图URL',
  category        VARCHAR(64)   DEFAULT NULL COMMENT '分类',
  tags            VARCHAR(512)  DEFAULT NULL COMMENT '标签(逗号分隔)',
  status          TINYINT       NOT NULL DEFAULT 0 COMMENT '状态: 0草稿 1已发布 2删除',
  view_count      INT           DEFAULT 0 COMMENT '浏览次数',
  publish_time    DATETIME      DEFAULT NULL COMMENT '发布时间',
  create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_site_id (site_id),
  KEY idx_category (category),
  KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='网站文章表';


-- ============================================================
-- 八、AIGC证照云平台
-- ============================================================

-- 28. 证照类型表
CREATE TABLE cert_type (
  id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '类型ID',
  type_name       VARCHAR(128)  NOT NULL COMMENT '类型名称: 身份证/营业执照/护照/驾驶证 等',
  type_code       VARCHAR(64)   NOT NULL COMMENT '类型编码',
  required_fields JSON          DEFAULT NULL COMMENT '必填字段配置JSON',
  status          TINYINT       NOT NULL DEFAULT 1 COMMENT '状态: 0停用 1启用',
  sort            INT           DEFAULT 0 COMMENT '排序',
  create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_type_code (type_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='证照类型表';


-- 29. 证照记录表
CREATE TABLE cert_record (
  id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '证照ID',
  user_id         BIGINT        NOT NULL COMMENT '用户ID',
  cert_type_id    BIGINT        NOT NULL COMMENT '证照类型ID',
  cert_name       VARCHAR(256)  NOT NULL COMMENT '证照名称',
  cert_no         VARCHAR(128)  DEFAULT NULL COMMENT '证照编号',
  holder_name     VARCHAR(64)   DEFAULT NULL COMMENT '持证人/公司名称',
  issue_authority VARCHAR(256)  DEFAULT NULL COMMENT '签发机关',
  issue_date      DATE          DEFAULT NULL COMMENT '签发日期',
  expire_date     DATE          DEFAULT NULL COMMENT '到期日期',
  fields_json     JSON          DEFAULT NULL COMMENT '扩展字段JSON',
  status          TINYINT       NOT NULL DEFAULT 1 COMMENT '状态: 0删除 1正常',
  create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_user_id (user_id),
  KEY idx_cert_type_id (cert_type_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='证照记录表';


-- 30. 证照附件表
CREATE TABLE cert_attachment (
  id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '附件ID',
  cert_id         BIGINT        NOT NULL COMMENT '证照ID',
  file_id         BIGINT        NOT NULL COMMENT '关联文件ID',
  attach_type     VARCHAR(32)   NOT NULL COMMENT '附件类型: ORIGINAL原图 PROCESSED处理图 THUMBNAIL缩略图',
  background      VARCHAR(16)   DEFAULT NULL COMMENT '底色: RED BLUE WHITE',
  photo_size      VARCHAR(32)   DEFAULT NULL COMMENT '照片尺寸: 一寸 二寸 护照 等',
  sort            INT           DEFAULT 0 COMMENT '排序',
  create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_cert_id (cert_id),
  KEY idx_file_id (file_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='证照附件表';


-- ============================================================
-- 初始化数据
-- ============================================================

-- 预置角色
INSERT INTO sys_role (role_name, role_key, role_sort, remark) VALUES
('超级管理员', 'super_admin', 1, '系统超级管理员'),
('管理员',     'admin',       2, '平台管理员'),
('操作员',     'operator',    3, '普通操作员'),
('审计员',     'auditor',     4, '日志审计员');

-- 预置证照类型
INSERT INTO cert_type (type_name, type_code, sort) VALUES
('身份证',     'ID_CARD',          1),
('营业执照',   'BUSINESS_LICENSE', 2),
('护照',       'PASSPORT',         3),
('驾驶证',     'DRIVER_LICENSE',   4),
('户口本',     'HOUSEHOLD_BOOK',   5),
('结婚证',     'MARRIAGE_CERT',    6),
('毕业证',     'DIPLOMA_CERT',     7),
('学位证',     'DEGREE_CERT',      8),
('社保卡',     'SOCIAL_SECURITY',  9),
('港澳通行证', 'HK_MACAU_PERMIT',  10);

-- 预置网站主题
INSERT INTO website_theme (theme_name, industry, style, color_scheme, is_preset, sort) VALUES
('企业商务', '通用', '商务', '蓝色系', 1, 1),
('科技创新', '科技', '科技', '深蓝系', 1, 2),
('简约时尚', '通用', '简约', '白灰系', 1, 3),
('教育培训', '教育', '简约', '绿色系', 1, 4),
('医疗健康', '医疗', '简约', '蓝色系', 1, 5);
