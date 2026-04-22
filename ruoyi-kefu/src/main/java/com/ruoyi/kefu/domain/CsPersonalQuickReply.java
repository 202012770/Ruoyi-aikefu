package com.ruoyi.kefu.domain;

import com.ruoyi.common.core.domain.BaseEntity;

public class CsPersonalQuickReply extends BaseEntity {
    private static final long serialVersionUID = 1L;
    private Long replyId;
    private Long userId;
    private String title;
    private String content;
    private Integer sortOrder;
    private String status;

    public Long getReplyId() { return replyId; }
    public void setReplyId(Long replyId) { this.replyId = replyId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
