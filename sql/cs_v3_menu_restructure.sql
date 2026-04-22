-- =============================================
-- 客服模块 V3 菜单重构 & 功能扩展
-- 执行前请确保已备份 sys_menu 数据
-- =============================================

-- ----------------------------
-- 1. 删除旧的客服菜单（2000-2199段）
-- ----------------------------
DELETE FROM sys_menu WHERE menu_id BETWEEN 2000 AND 2199;

-- ----------------------------
-- 2. 新增个人快捷回复表
-- ----------------------------
DROP TABLE IF EXISTS cs_personal_quick_reply;
CREATE TABLE cs_personal_quick_reply (
  reply_id        bigint(20)    NOT NULL AUTO_INCREMENT  COMMENT '快捷回复ID',
  user_id         bigint(20)    NOT NULL                 COMMENT '所属客服用户ID',
  title           varchar(100)  NOT NULL DEFAULT ''      COMMENT '标题',
  content         varchar(1000) NOT NULL DEFAULT ''      COMMENT '回复内容',
  sort_order      int(4)        DEFAULT 0                COMMENT '排序',
  status          char(1)       NOT NULL DEFAULT '0'     COMMENT '状态（0正常 1停用）',
  create_by       varchar(64)   DEFAULT ''               COMMENT '创建者',
  create_time     datetime      DEFAULT NULL             COMMENT '创建时间',
  update_by       varchar(64)   DEFAULT ''               COMMENT '更新者',
  update_time     datetime      DEFAULT NULL             COMMENT '更新时间',
  PRIMARY KEY (reply_id),
  KEY idx_user_id (user_id)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='个人快捷回复表';

-- ----------------------------
-- 3. 扩展 cs_agent_config 表，增加坐席状态字段描述
--    status: 0=在线 1=忙碌 2=离线 3=离开
--    如果已有 status 字段且只有 0/1/2，增加 3=离开 即可
-- ----------------------------
-- 无需ALTER，status 字段已为 CHAR(1)，新增 '3' 作为离开状态即可

-- ----------------------------
-- 4. 为 cs_session 表增加 source 字段（聊天入口来源，用于入口统计）
-- ----------------------------
ALTER TABLE cs_session ADD COLUMN source VARCHAR(50) DEFAULT 'web' COMMENT '咨询来源（web/app/wechat/api）' AFTER rate_invited;
-- 如果已存在则忽略报错

-- ----------------------------
-- 5. 菜单重构 —— 一级菜单
-- ----------------------------
-- 会话管理
insert into sys_menu values('2000', '会话管理', '0', '5', 'csSession', null, '', '', 1, 0, 'M', '0', '0', '', 'message', 'admin', sysdate(), '', null, '会话管理目录');
-- 会话平台设置
insert into sys_menu values('2100', '平台设置', '0', '6', 'csSettings', null, '', '', 1, 0, 'M', '0', '0', '', 'system', 'admin', sysdate(), '', null, '会话平台设置目录');

-- ----------------------------
-- 6. 会话管理 → 二级菜单
-- ----------------------------
-- 我的会话（目录）
insert into sys_menu values('2010', '我的会话', '2000', '1', 'mySession', null, '', '', 1, 0, 'M', '0', '0', '', 'user', 'admin', sysdate(), '', null, '我的会话目录');
-- 会话查询（目录）
insert into sys_menu values('2020', '会话查询', '2000', '2', 'sessionQuery', null, '', '', 1, 0, 'M', '0', '0', '', 'search', 'admin', sysdate(), '', null, '会话查询目录');
-- 报表（目录）
insert into sys_menu values('2030', '报表', '2000', '3', 'report', null, '', '', 1, 0, 'M', '0', '0', '', 'chart', 'admin', sysdate(), '', null, '报表目录');

-- ----------------------------
-- 7. 我的会话 → 三级菜单
-- ----------------------------
insert into sys_menu values('2011', '当前会话', '2010', '1', 'currentSession', 'kefu/currentSession/index', '', '', 1, 0, 'C', '0', '0', 'customer:workspace:view', 'phone', 'admin', sysdate(), '', null, '当前会话（客服工作台）');
insert into sys_menu values('2012', '历史会话', '2010', '2', 'historySession', 'kefu/historySession/index', '', '', 1, 0, 'C', '0', '0', 'customer:session:list', 'time-range', 'admin', sysdate(), '', null, '历史会话记录');
insert into sys_menu values('2013', '个人会话设置', '2010', '3', 'personalSettings', 'kefu/personalSettings/index', '', '', 1, 0, 'C', '0', '0', 'customer:personal:view', 'setting', 'admin', sysdate(), '', null, '个人会话设置');

-- ----------------------------
-- 8. 会话查询 → 三级菜单
-- ----------------------------
insert into sys_menu values('2021', '高级查询', '2020', '1', 'advancedQuery', 'kefu/advancedQuery/index', '', '', 1, 0, 'C', '0', '0', 'customer:session:list', 'log', 'admin', sysdate(), '', null, '会话高级查询');

-- ----------------------------
-- 9. 报表 → 三级菜单
-- ----------------------------
insert into sys_menu values('2031', '报表总览', '2030', '1', 'reportOverview', 'kefu/reportOverview/index', '', '', 1, 0, 'C', '0', '0', 'customer:report:view', 'dashboard', 'admin', sysdate(), '', null, '报表总览');
insert into sys_menu values('2032', '时间趋势', '2030', '2', 'timeTrend', 'kefu/timeTrend/index', '', '', 1, 0, 'C', '0', '0', 'customer:report:view', 'chart', 'admin', sysdate(), '', null, '时间趋势');
insert into sys_menu values('2033', '聊天入口统计', '2030', '3', 'chatEntryStats', 'kefu/chatEntryStats/index', '', '', 1, 0, 'C', '0', '0', 'customer:report:view', 'international', 'admin', sysdate(), '', null, '聊天入口统计');
insert into sys_menu values('2034', '客服工作量', '2030', '4', 'agentWorkload', 'kefu/agentWorkload/index', '', '', 1, 0, 'C', '0', '0', 'customer:report:view', 'peoples', 'admin', sysdate(), '', null, '客服工作量');
insert into sys_menu values('2035', '客服满意度', '2030', '5', 'agentSatisfaction', 'kefu/agentSatisfaction/index', '', '', 1, 0, 'C', '0', '0', 'customer:report:view', 'star', 'admin', sysdate(), '', null, '客服满意度');
insert into sys_menu values('2036', '一次性解决率', '2030', '6', 'firstContactRate', 'kefu/firstContactRate/index', '', '', 1, 0, 'C', '0', '0', 'customer:report:view', 'checkbox', 'admin', sysdate(), '', null, '一次性解决率');

-- ----------------------------
-- 10. 会话平台设置 → 二级菜单
-- ----------------------------
insert into sys_menu values('2101', '公共快捷回复', '2100', '1', 'quickReplyConfig', 'kefu/quickReplyConfig/index', '', '', 1, 0, 'C', '0', '0', 'customer:quickReply:view', 'message', 'admin', sysdate(), '', null, '公共快捷回复配置');
insert into sys_menu values('2102', '坐席分配策略', '2100', '2', 'assignmentConfig', 'kefu/assignmentConfig/index', '', '', 1, 0, 'C', '0', '0', 'customer:assignment:view', 'edit', 'admin', sysdate(), '', null, '坐席分配策略');
insert into sys_menu values('2103', '邀评配置', '2100', '3', 'ratingConfig', 'kefu/ratingConfig/index', '', '', 1, 0, 'C', '0', '0', 'customer:rating:view', 'star', 'admin', sysdate(), '', null, '邀评配置');

-- ----------------------------
-- 11. 按钮权限（当前会话相关）
-- ----------------------------
insert into sys_menu values('2050', '会话接入', '2011', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'customer:session:accept', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2051', '会话关闭', '2011', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'customer:session:close', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2052', '消息发送', '2011', '3', '', '', '', '', 1, 0, 'F', '0', '0', 'customer:message:send', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2053', '邀请评价', '2011', '4', '', '', '', '', 1, 0, 'F', '0', '0', 'customer:session:rate', '#', 'admin', sysdate(), '', null, '');

-- 快捷回复按钮权限
insert into sys_menu values('2060', '快捷回复查询', '2101', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'customer:quickReply:list', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2061', '快捷回复新增', '2101', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'customer:quickReply:add', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2062', '快捷回复修改', '2101', '3', '', '', '', '', 1, 0, 'F', '0', '0', 'customer:quickReply:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2063', '快捷回复删除', '2101', '4', '', '', '', '', 1, 0, 'F', '0', '0', 'customer:quickReply:remove', '#', 'admin', sysdate(), '', null, '');

-- 分配策略按钮权限
insert into sys_menu values('2070', '策略查询', '2102', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'customer:assignment:list', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2071', '策略修改', '2102', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'customer:assignment:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2072', '坐席配置', '2102', '3', '', '', '', '', 1, 0, 'F', '0', '0', 'customer:assignment:agent', '#', 'admin', sysdate(), '', null, '');

-- 邀评按钮权限
insert into sys_menu values('2080', '评价配置查询', '2103', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'customer:rating:list', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2081', '评价配置修改', '2103', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'customer:rating:edit', '#', 'admin', sysdate(), '', null, '');

-- 个人设置权限
insert into sys_menu values('2090', '个人快捷回复管理', '2013', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'customer:personal:quickReply', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2091', '状态切换', '2013', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'customer:personal:status', '#', 'admin', sysdate(), '', null, '');

-- 报表权限
insert into sys_menu values('2095', '报表查看', '2031', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'customer:report:view', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2096', '报表导出', '2031', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'customer:report:export', '#', 'admin', sysdate(), '', null, '');
