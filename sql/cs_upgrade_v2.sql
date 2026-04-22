-- =============================================
-- 客服模块 V2 升级脚本
-- 包含：分配策略、排队管理、邀评系统、菜单重构、Redis/MQ支持
-- =============================================

-- ----------------------------
-- 1. 分配策略配置表
-- ----------------------------
DROP TABLE IF EXISTS cs_assignment_config;
CREATE TABLE cs_assignment_config (
  config_id     bigint(20)    NOT NULL AUTO_INCREMENT  COMMENT '配置ID',
  config_key    varchar(100)  NOT NULL                 COMMENT '配置键',
  config_value  varchar(500)  NOT NULL DEFAULT ''      COMMENT '配置值',
  config_desc   varchar(500)  DEFAULT ''               COMMENT '配置说明',
  create_by     varchar(64)   DEFAULT ''               COMMENT '创建者',
  create_time   datetime      DEFAULT NULL             COMMENT '创建时间',
  update_by     varchar(64)   DEFAULT ''               COMMENT '更新者',
  update_time   datetime      DEFAULT NULL             COMMENT '更新时间',
  PRIMARY KEY (config_id),
  UNIQUE KEY uk_config_key (config_key)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='客服分配策略配置表';

INSERT INTO cs_assignment_config (config_key, config_value, config_desc, create_by, create_time) VALUES
('assignment.strategy', 'MANUAL', '分配策略: MANUAL-手动接入, ROUND_ROBIN-轮询, LEAST_LOADED-最少会话优先, RANDOM-随机', 'admin', sysdate()),
('assignment.max_sessions_per_agent', '5', '每个客服最大同时服务会话数', 'admin', sysdate()),
('assignment.max_queue_size', '100', '最大排队等待数', 'admin', sysdate()),
('assignment.avg_service_seconds', '300', '预估平均服务时长（秒）', 'admin', sysdate()),
('assignment.queue_timeout_seconds', '600', '排队超时时间（秒）', 'admin', sysdate()),
('assignment.auto_welcome', '1', '是否自动发送欢迎语: 0-否 1-是', 'admin', sysdate()),
('assignment.welcome_message', '您好，欢迎咨询！正在为您分配客服，请稍候...', '欢迎语内容', 'admin', sysdate());

-- ----------------------------
-- 2. 坐席能力配置表
-- ----------------------------
DROP TABLE IF EXISTS cs_agent_config;
CREATE TABLE cs_agent_config (
  agent_id          bigint(20)    NOT NULL               COMMENT '客服用户ID',
  max_sessions      int(4)        DEFAULT 5              COMMENT '最大同时服务会话数',
  priority_level    int(4)        DEFAULT 1              COMMENT '优先级（1-10）',
  skill_groups      varchar(500)  DEFAULT ''             COMMENT '技能组标签',
  status            char(1)       DEFAULT '0'            COMMENT '坐席状态（0可接待 1忙碌 2离线）',
  create_by         varchar(64)   DEFAULT ''             COMMENT '创建者',
  create_time       datetime      DEFAULT NULL           COMMENT '创建时间',
  update_by         varchar(64)   DEFAULT ''             COMMENT '更新者',
  update_time       datetime      DEFAULT NULL           COMMENT '更新时间',
  remark            varchar(500)  DEFAULT NULL           COMMENT '备注',
  PRIMARY KEY (agent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客服坐席能力配置表';

-- ----------------------------
-- 3. 满意度评价配置表
-- ----------------------------
DROP TABLE IF EXISTS cs_rating_config;
CREATE TABLE cs_rating_config (
  config_id     bigint(20)    NOT NULL AUTO_INCREMENT  COMMENT '配置ID',
  config_key    varchar(100)  NOT NULL                 COMMENT '配置键',
  config_value  varchar(500)  NOT NULL DEFAULT ''      COMMENT '配置值',
  config_desc   varchar(500)  DEFAULT ''               COMMENT '配置说明',
  create_by     varchar(64)   DEFAULT ''               COMMENT '创建者',
  create_time   datetime      DEFAULT NULL             COMMENT '创建时间',
  update_by     varchar(64)   DEFAULT ''               COMMENT '更新者',
  update_time   datetime      DEFAULT NULL             COMMENT '更新时间',
  PRIMARY KEY (config_id),
  UNIQUE KEY uk_config_key (config_key)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='满意度评价配置表';

INSERT INTO cs_rating_config (config_key, config_value, config_desc, create_by, create_time) VALUES
('rating.max_stars', '5', '最大评分星级（1-10）', 'admin', sysdate()),
('rating.labels', '非常不满意,不满意,一般,满意,非常满意', '各星级对应的标签，逗号分隔', 'admin', sysdate()),
('rating.require_comment', '0', '是否必须填写评价内容: 0-否 1-是', 'admin', sysdate()),
('rating.auto_invite', '1', '会话结束时是否自动邀请评价: 0-否 1-是', 'admin', sysdate()),
('rating.invite_message', '请对本次服务进行评价，您的反馈是我们改进的动力！', '邀评提示语', 'admin', sysdate()),
('rating.thank_message', '感谢您的评价！祝您生活愉快。', '评价完成后的感谢语', 'admin', sysdate());

-- ----------------------------
-- 4. 为 cs_session 增加排队和邀评字段（如已执行过分配升级SQL请忽略ALTER报错）
-- ----------------------------
ALTER TABLE cs_session ADD COLUMN queue_position INT(4) DEFAULT 0 COMMENT '排队位置' AFTER remark;
ALTER TABLE cs_session ADD COLUMN queue_enter_time DATETIME DEFAULT NULL COMMENT '进入排队时间' AFTER queue_position;
ALTER TABLE cs_session ADD COLUMN rate_invited CHAR(1) DEFAULT '0' COMMENT '是否已邀评（0否1是）' AFTER queue_enter_time;

-- ----------------------------
-- 5. 菜单重构
-- ----------------------------
-- 删除旧的分配策略菜单（如果之前插入过2005）
DELETE FROM sys_menu WHERE menu_id IN (2005, 2040, 2041, 2042);

-- 新增顶级菜单：会话平台设置（与客服管理同级）
insert into sys_menu values('2100', '平台设置', '0', '6', 'csSettings', null, '', '', 1, 0, 'M', '0', '0', '', 'system', 'admin', sysdate(), '', null, '客服平台设置目录');

-- 分配策略（移到平台设置下）
insert into sys_menu values('2101', '分配策略', '2100', '1', 'assignmentConfig', 'kefu/assignmentConfig/index', '', '', 1, 0, 'C', '0', '0', 'customer:assignment:view', 'edit', 'admin', sysdate(), '', null, '客服分配策略配置');
insert into sys_menu values('2110', '策略查询', '2101', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'customer:assignment:list', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2111', '策略修改', '2101', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'customer:assignment:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2112', '坐席配置', '2101', '3', '', '', '', '', 1, 0, 'F', '0', '0', 'customer:assignment:agent', '#', 'admin', sysdate(), '', null, '');

-- 邀评设置
insert into sys_menu values('2102', '邀评设置', '2100', '2', 'ratingConfig', 'kefu/ratingConfig/index', '', '', 1, 0, 'C', '0', '0', 'customer:rating:view', 'star', 'admin', sysdate(), '', null, '满意度评价配置');
insert into sys_menu values('2120', '评价配置查询', '2102', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'customer:rating:list', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2121', '评价配置修改', '2102', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'customer:rating:edit', '#', 'admin', sysdate(), '', null, '');
