package com.ruoyi.kefu.mapper;

import com.ruoyi.kefu.domain.CsQuickReply;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 快捷回复Mapper接口
 */
@Mapper
public interface CsQuickReplyMapper {

    public CsQuickReply selectCsQuickReplyById(Long replyId);

    public List<CsQuickReply> selectCsQuickReplyList(CsQuickReply csQuickReply);

    public int insertCsQuickReply(CsQuickReply csQuickReply);

    public int updateCsQuickReply(CsQuickReply csQuickReply);

    public int deleteCsQuickReplyById(Long replyId);

    //public int deleteCsQuickReplyByIds(String[] replyIds);

    public int deleteCsQuickReplyByIds(Long[] replyIds);
}
