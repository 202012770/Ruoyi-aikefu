package com.ruoyi.kefu.service;

import com.ruoyi.kefu.domain.CsMessage;
import java.util.List;

/**
 * 聊天消息Service接口
 */
public interface ICsMessageService {

    public CsMessage selectCsMessageById(Long messageId);

    public List<CsMessage> selectCsMessageList(CsMessage csMessage);

    public List<CsMessage> selectMessagesBySessionId(Long sessionId);

    public int insertCsMessage(CsMessage csMessage);

    public int updateMessagesRead(Long sessionId, Long readerId);

    public int countUnreadMessages(Long sessionId, Long userId);
}
