package com.ruoyi.kefu.domain;

import com.ruoyi.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 快捷回复对象 cs_quick_reply
 */
public class CsQuickReply extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 快捷回复ID */
    private Long replyId;

    /** 标题 */
    private String title;

    /** 回复内容 */
    private String content;

    /** 排序 */
    private Integer sortOrder;

    /** 状态（0正常 1停用） */
    private String status;

    public Long getReplyId() {
        return replyId;
    }

    public void setReplyId(Long replyId) {
        this.replyId = replyId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("replyId", getReplyId())
                .append("title", getTitle())
                .append("content", getContent())
                .append("sortOrder", getSortOrder())
                .append("status", getStatus())
                .append("createTime", getCreateTime())
                .toString();
    }
}
