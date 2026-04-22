package com.ruoyi.kefu.mapper;

import com.ruoyi.kefu.domain.CsMessage;
import java.util.List;

/**
 * 聊天消息Mapper接口
 */
public interface CsMessageMapper {

    /**
     * 查询消息
     */
    public CsMessage selectCsMessageById(Long messageId);

    /**
     * 查询消息列表
     */
    public List<CsMessage> selectCsMessageList(CsMessage csMessage);

    /**
     * 根据会话ID查询消息列表
     */
    public List<CsMessage> selectMessagesBySessionId(Long sessionId);

    /**
     * 新增消息
     */
    public int insertCsMessage(CsMessage csMessage);

    /**
     * 标记消息为已读
     */
    public int updateMessagesRead(Long sessionId, Long readerId);

    /**
     * 统计未读消息数
     */
    public int countUnreadMessages(Long sessionId, Long userId);
}
