package com.ruoyi.kefu.mapper;

import com.ruoyi.kefu.domain.CsPersonalQuickReply;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
@Mapper
public interface CsPersonalQuickReplyMapper {
    List<CsPersonalQuickReply> selectByUserId(Long userId);
    CsPersonalQuickReply selectById(Long replyId);
    int insert(CsPersonalQuickReply reply);
    int update(CsPersonalQuickReply reply);
    int deleteById(Long replyId);
    int deleteByIds(Long[] replyIds);
}
