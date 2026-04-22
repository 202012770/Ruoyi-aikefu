package com.ruoyi.kefu.mq;

import java.io.Serializable;

/**
 * 聊天消息保存DTO（用于 RabbitMQ 传输）
 */
public class CsMessageDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long sessionId;
    private Long senderId;
    private String senderName;
    private String senderType;
    private String contentType;
    private String content;

    public CsMessageDTO() {}

    public CsMessageDTO(Long sessionId, Long senderId, String senderName,
                         String senderType, String contentType, String content) {
        this.sessionId = sessionId;
        this.senderId = senderId;
        this.senderName = senderName;
        this.senderType = senderType;
        this.contentType = contentType;
        this.content = content;
    }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }
    public Long getSenderId() { return senderId; }
    public void setSenderId(Long senderId) { this.senderId = senderId; }
    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }
    public String getSenderType() { return senderType; }
    public void setSenderType(String senderType) { this.senderType = senderType; }
    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
