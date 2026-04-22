package com.ruoyi.kefu.service.impl;

import com.ruoyi.kefu.domain.CsMessage;
import com.ruoyi.kefu.mapper.CsMessageMapper;
import com.ruoyi.kefu.service.ICsMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 聊天消息Service业务层处理
 */
@Service
public class CsMessageServiceImpl implements ICsMessageService {

    @Autowired
    private CsMessageMapper csMessageMapper;

    @Override
    public CsMessage selectCsMessageById(Long messageId) {
        return csMessageMapper.selectCsMessageById(messageId);
    }

    @Override
    public List<CsMessage> selectCsMessageList(CsMessage csMessage) {
        return csMessageMapper.selectCsMessageList(csMessage);
    }

    @Override
    public List<CsMessage> selectMessagesBySessionId(Long sessionId) {
        return csMessageMapper.selectMessagesBySessionId(sessionId);
    }

    @Override
    public int insertCsMessage(CsMessage csMessage) {
        return csMessageMapper.insertCsMessage(csMessage);
    }

    @Override
    public int updateMessagesRead(Long sessionId, Long readerId) {
        return csMessageMapper.updateMessagesRead(sessionId, readerId);
    }

    @Override
    public int countUnreadMessages(Long sessionId, Long userId) {
        return csMessageMapper.countUnreadMessages(sessionId, userId);
    }
}
