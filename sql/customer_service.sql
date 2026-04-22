-- =============================================
-- 若依客服模块 - 数据库脚本
-- 请在若依数据库中执行此脚本
-- =============================================

-- ----------------------------
-- 1. 客服会话表
-- ----------------------------
DROP TABLE IF EXISTS cs_session;
CREATE TABLE cs_session (
  session_id      BIGINT(20)    NOT NULL AUTO_INCREMENT  COMMENT '会话ID',
  session_no      VARCHAR(64)   NOT NULL DEFAULT ''      COMMENT '会话编号',
  user_id         BIGINT(20)    NOT NULL DEFAULT 0       COMMENT '访客用户ID',
  user_name       VARCHAR(64)   NOT NULL DEFAULT ''      COMMENT '访客用户名',
  cs_user_id      BIGINT(20)    DEFAULT NULL             COMMENT '客服用户ID',
  cs_user_name    VARCHAR(64)   DEFAULT ''               COMMENT '客服用户名',
  status          CHAR(1)       NOT NULL DEFAULT '0'     COMMENT '会话状态（0等待中 1进行中 2已结束）',
  start_time      DATETIME      DEFAULT NULL             COMMENT '会话开始时间',
  end_time        DATETIME      DEFAULT NULL             COMMENT '会话结束时间',
  rating          INT(1)        DEFAULT NULL             COMMENT '评分（1-5）',
  rating_content  VARCHAR(500)  DEFAULT ''               COMMENT '评价内容',
  create_time     DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time     DATETIME      DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  remark          VARCHAR(500)  DEFAULT NULL             COMMENT '备注',
  PRIMARY KEY (session_id),
  UNIQUE KEY uk_session_no (session_no),
  KEY idx_user_id (user_id),
  KEY idx_cs_user_id (cs_user_id),
  KEY idx_status (status)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='客服会话表';

-- ----------------------------
-- 2. 聊天消息表
-- ----------------------------
DROP TABLE IF EXISTS cs_message;
CREATE TABLE cs_message (
  message_id      BIGINT(20)    NOT NULL AUTO_INCREMENT  COMMENT '消息ID',
  session_id      BIGINT(20)    NOT NULL                 COMMENT '会话ID',
  sender_id       BIGINT(20)    NOT NULL                 COMMENT '发送者ID',
  sender_name     VARCHAR(64)   NOT NULL DEFAULT ''      COMMENT '发送者名称',
  sender_type     CHAR(1)       NOT NULL DEFAULT '0'     COMMENT '发送者类型（0访客 1客服 2系统）',
  content_type    CHAR(1)       NOT NULL DEFAULT '0'     COMMENT '消息类型（0文本 1图片 2文件）',
  content         TEXT                                   COMMENT '消息内容',
  is_read         CHAR(1)       NOT NULL DEFAULT '0'     COMMENT '是否已读（0未读 1已读）',
  create_time     DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  PRIMARY KEY (message_id),
  KEY idx_session_id (session_id),
  KEY idx_sender_id (sender_id)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='聊天消息表';

-- ----------------------------
-- 3. 快捷回复表
-- ----------------------------
DROP TABLE IF EXISTS cs_quick_reply;
CREATE TABLE cs_quick_reply (
  reply_id        BIGINT(20)    NOT NULL AUTO_INCREMENT  COMMENT '快捷回复ID',
  title           VARCHAR(100)  NOT NULL DEFAULT ''      COMMENT '标题',
  content         VARCHAR(1000) NOT NULL DEFAULT ''      COMMENT '回复内容',
  sort_order      INT(4)        DEFAULT 0                COMMENT '排序',
  status          CHAR(1)       NOT NULL DEFAULT '0'     COMMENT '状态（0正常 1停用）',
  create_by       VARCHAR(64)   DEFAULT ''               COMMENT '创建者',
  create_time     DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_by       VARCHAR(64)   DEFAULT ''               COMMENT '更新者',
  update_time     DATETIME      DEFAULT NULL             COMMENT '更新时间',
  remark          VARCHAR(500)  DEFAULT NULL             COMMENT '备注',
  PRIMARY KEY (reply_id)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='快捷回复表';

-- ----------------------------
-- 4. 插入菜单数据
-- ----------------------------
-- 一级菜单：客服管理
INSERT INTO sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, remark)
VALUES ('客服管理', 0, 10, '#', 'M', '0', '', 'fa fa-headphones', 'admin', SYSDATE(), '客服管理目录');

-- 获取刚插入的菜单ID（用变量保存）
SET @parentId = LAST_INSERT_ID();

-- 二级菜单：会话管理
INSERT INTO sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, remark)
VALUES ('会话管理', @parentId, 1, '/customer/session', 'C', '0', 'customer:session:view', '#', 'admin', SYSDATE(), '会话管理菜单');

SET @sessionMenuId = LAST_INSERT_ID();

-- 会话管理按钮
INSERT INTO sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, remark)
VALUES ('会话查询', @sessionMenuId, 1, '#', 'F', '0', 'customer:session:list', '#', 'admin', SYSDATE(), '');
INSERT INTO sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, remark)
VALUES ('会话接入', @sessionMenuId, 2, '#', 'F', '0', 'customer:session:accept', '#', 'admin', SYSDATE(), '');
INSERT INTO sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, remark)
VALUES ('会话结束', @sessionMenuId, 3, '#', 'F', '0', 'customer:session:close', '#', 'admin', SYSDATE(), '');

-- 二级菜单：在线客服工作台
INSERT INTO sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, remark)
VALUES ('客服工作台', @parentId, 2, '/customer/workspace', 'C', '0', 'customer:workspace:view', '#', 'admin', SYSDATE(), '客服工作台');

-- 二级菜单：快捷回复管理
INSERT INTO sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, remark)
VALUES ('快捷回复', @parentId, 3, '/customer/quickReply', 'C', '0', 'customer:quickReply:view', '#', 'admin', SYSDATE(), '快捷回复菜单');

SET @quickReplyMenuId = LAST_INSERT_ID();

INSERT INTO sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, remark)
VALUES ('快捷回复查询', @quickReplyMenuId, 1, '#', 'F', '0', 'customer:quickReply:list', '#', 'admin', SYSDATE(), '');
INSERT INTO sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, remark)
VALUES ('快捷回复新增', @quickReplyMenuId, 2, '#', 'F', '0', 'customer:quickReply:add', '#', 'admin', SYSDATE(), '');
INSERT INTO sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, remark)
VALUES ('快捷回复修改', @quickReplyMenuId, 3, '#', 'F', '0', 'customer:quickReply:edit', '#', 'admin', SYSDATE(), '');
INSERT INTO sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, remark)
VALUES ('快捷回复删除', @quickReplyMenuId, 4, '#', 'F', '0', 'customer:quickReply:remove', '#', 'admin', SYSDATE(), '');

-- 二级菜单：消息记录
INSERT INTO sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, remark)
VALUES ('消息记录', @parentId, 4, '/customer/message', 'C', '0', 'customer:message:view', '#', 'admin', SYSDATE(), '消息记录菜单');

-- ----------------------------
-- 5. 插入示例快捷回复
-- ----------------------------
INSERT INTO cs_quick_reply (title, content, sort_order, status, create_by, create_time) VALUES
('欢迎语', '您好，欢迎咨询！请问有什么可以帮助您的？', 1, '0', 'admin', SYSDATE()),
('稍等片刻', '请稍等片刻，我正在为您查询相关信息。', 2, '0', 'admin', SYSDATE()),
('感谢反馈', '感谢您的反馈，我们会尽快处理。', 3, '0', 'admin', SYSDATE()),
('结束语', '感谢您的咨询，祝您生活愉快！如有其他问题，欢迎随时联系我们。', 4, '0', 'admin', SYSDATE());
