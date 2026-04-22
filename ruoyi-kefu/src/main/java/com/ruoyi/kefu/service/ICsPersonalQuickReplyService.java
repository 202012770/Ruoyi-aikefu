package com.ruoyi.kefu.service;

import com.ruoyi.kefu.domain.CsPersonalQuickReply;
import java.util.List;

public interface ICsPersonalQuickReplyService {
    List<CsPersonalQuickReply> selectByUserId(Long userId);

    List<CsPersonalQuickReply> selectList(CsPersonalQuickReply query);

    CsPersonalQuickReply selectById(Long replyId);
    int insert(CsPersonalQuickReply reply);
    int update(CsPersonalQuickReply reply);
    int deleteById(Long replyId);
    int deleteByIds(Long[] replyIds);
}
