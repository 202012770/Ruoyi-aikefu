package com.ruoyi.kefu.service.impl;

import com.ruoyi.common.core.text.Convert;
import com.ruoyi.kefu.domain.CsQuickReply;
import com.ruoyi.kefu.mapper.CsQuickReplyMapper;
import com.ruoyi.kefu.service.ICsQuickReplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 快捷回复Service业务层处理
 */
@Service
public class CsQuickReplyServiceImpl implements ICsQuickReplyService {

    @Autowired
    private CsQuickReplyMapper csQuickReplyMapper;

    @Override
    public CsQuickReply selectCsQuickReplyById(Long replyId) {
        return csQuickReplyMapper.selectCsQuickReplyById(replyId);
    }

    @Override
    public List<CsQuickReply> selectCsQuickReplyList(CsQuickReply csQuickReply) {
        return csQuickReplyMapper.selectCsQuickReplyList(csQuickReply);
    }

    @Override
    public int insertCsQuickReply(CsQuickReply csQuickReply) {
        return csQuickReplyMapper.insertCsQuickReply(csQuickReply);
    }

    @Override
    public int updateCsQuickReply(CsQuickReply csQuickReply) {
        return csQuickReplyMapper.updateCsQuickReply(csQuickReply);
    }

    @Override
    public int deleteCsQuickReplyById(Long replyId) {
        return csQuickReplyMapper.deleteCsQuickReplyById(replyId);
    }

    @Override
    public int deleteCsQuickReplyByIds(Long[] replyIds) {
        return csQuickReplyMapper.deleteCsQuickReplyByIds(replyIds);
    }
}
