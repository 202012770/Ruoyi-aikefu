package com.ruoyi.kefu.service;

import com.ruoyi.kefu.domain.CsQuickReply;
import java.util.List;

/**
 * 快捷回复Service接口
 */
public interface ICsQuickReplyService {

    public CsQuickReply selectCsQuickReplyById(Long replyId);

    public List<CsQuickReply> selectCsQuickReplyList(CsQuickReply csQuickReply);

    public int insertCsQuickReply(CsQuickReply csQuickReply);

    public int updateCsQuickReply(CsQuickReply csQuickReply);

    public int deleteCsQuickReplyById(Long replyId);

    public int deleteCsQuickReplyByIds(Long[] replyIds);
}
