-- =============================================
-- 客服模块升级 - 分配策略 & 排队管理
-- 在原有客服模块基础上执行此脚本
-- =============================================

-- ----------------------------
-- 1. 客服分配策略配置表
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

-- 初始化默认配置
INSERT INTO cs_assignment_config (config_key, config_value, config_desc, create_by, create_time) VALUES
('assignment.strategy', 'MANUAL', '分配策略: MANUAL-手动接入, ROUND_ROBIN-轮询分配, LEAST_LOADED-最少会话优先, RANDOM-随机分配', 'admin', sysdate()),
('assignment.max_sessions_per_agent', '5', '每个客服最大同时服务会话数', 'admin', sysdate()),
('assignment.max_queue_size', '100', '最大排队等待数，超过则提示繁忙', 'admin', sysdate()),
('assignment.avg_service_seconds', '300', '预估平均每个会话服务时长（秒），用于计算排队等待时间', 'admin', sysdate()),
('assignment.queue_timeout_seconds', '600', '排队超时时间（秒），超过自动关闭等待会话', 'admin', sysdate()),
('assignment.auto_welcome', '1', '是否自动发送欢迎语: 0-否 1-是', 'admin', sysdate()),
('assignment.welcome_message', '您好，欢迎咨询！正在为您分配客服，请稍候...', '自动欢迎语内容', 'admin', sysdate());

-- ----------------------------
-- 2. 客服坐席能力配置表
-- ----------------------------
DROP TABLE IF EXISTS cs_agent_config;
CREATE TABLE cs_agent_config (
  agent_id          bigint(20)    NOT NULL               COMMENT '客服用户ID（关联sys_user.user_id）',
  max_sessions      int(4)        DEFAULT 5              COMMENT '最大同时服务会话数（覆盖全局配置）',
  priority_level    int(4)        DEFAULT 1              COMMENT '优先级（1-10，数字越大越优先接待）',
  skill_groups      varchar(500)  DEFAULT ''             COMMENT '技能组标签，逗号分隔（如：售前,售后,技术）',
  status            char(1)       DEFAULT '0'            COMMENT '坐席状态（0在线可接待 1忙碌 2离线）',
  create_by         varchar(64)   DEFAULT ''             COMMENT '创建者',
  create_time       datetime      DEFAULT NULL           COMMENT '创建时间',
  update_by         varchar(64)   DEFAULT ''             COMMENT '更新者',
  update_time       datetime      DEFAULT NULL           COMMENT '更新时间',
  remark            varchar(500)  DEFAULT NULL           COMMENT '备注',
  PRIMARY KEY (agent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客服坐席能力配置表';

-- ----------------------------
-- 3. 为 cs_session 表增加排队相关字段
-- ----------------------------
ALTER TABLE cs_session ADD COLUMN queue_position INT(4) DEFAULT 0 COMMENT '排队位置（0表示不在排队中）' AFTER remark;
ALTER TABLE cs_session ADD COLUMN queue_enter_time DATETIME DEFAULT NULL COMMENT '进入排队时间' AFTER queue_position;

-- ----------------------------
-- 4. 增加菜单：分配策略配置
-- ----------------------------
-- 注意：parent_id=2000 是客服管理的一级菜单ID，请根据你实际的ID调整
insert into sys_menu values('2005', '分配策略', '2000', '5', 'assignmentConfig', 'kefu/assignmentConfig/index', '', '', 1, 0, 'C', '0', '0', 'customer:assignment:view', 'edit', 'admin', sysdate(), '', null, '客服分配策略配置');

-- 分配策略按钮权限
insert into sys_menu values('2040', '策略查询', '2005', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'customer:assignment:list', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2041', '策略修改', '2005', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'customer:assignment:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2042', '坐席配置', '2005', '3', '', '', '', '', 1, 0, 'F', '0', '0', 'customer:assignment:agent', '#', 'admin', sysdate(), '', null, '');
