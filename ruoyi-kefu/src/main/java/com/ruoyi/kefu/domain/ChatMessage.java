package com.ruoyi.kefu.domain;

import java.io.Serializable;

/**
 * WebSocket 消息传输对象
 */
public class ChatMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 消息类型：CHAT-聊天, INIT-初始化, ACCEPT-接入, CLOSE-关闭, SYSTEM-系统消息, TYPING-正在输入 */
    private String type;

    /** 会话ID */
    private Long sessionId;

    /** 会话编号 */
    private String sessionNo;

    /** 发送者ID */
    private Long senderId;

    /** 发送者名称 */
    private String senderName;

    /** 发送者类型：0-访客, 1-客服 */
    private String senderType;

    /** 消息内容 */
    private String content;

    /** 消息内容类型：0-文本, 1-图片 */
    private String contentType;

    /** 时间戳 */
    private String timestamp;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public String getSessionNo() {
        return sessionNo;
    }

    public void setSessionNo(String sessionNo) {
        this.sessionNo = sessionNo;
    }

    public Long getSenderId() {
        return senderId;
    }

    public void setSenderId(Long senderId) {
        this.senderId = senderId;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getSenderType() {
        return senderType;
    }

    public void setSenderType(String senderType) {
        this.senderType = senderType;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}
