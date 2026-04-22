package com.ruoyi.kefu.service.impl;

import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.kefu.domain.CsPersonalQuickReply;
import com.ruoyi.kefu.mapper.CsPersonalQuickReplyMapper;
import com.ruoyi.kefu.service.ICsPersonalQuickReplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 个人快捷回复Service实现
 */
@Service
public class CsPersonalQuickReplyServiceImpl implements ICsPersonalQuickReplyService {

    @Autowired
    private CsPersonalQuickReplyMapper csPersonalQuickReplyMapper;

    /**
     * 按用户ID查询个人快捷回复列表
     */
    @Override
    public List<CsPersonalQuickReply> selectByUserId(Long userId) {
        return csPersonalQuickReplyMapper.selectByUserId(userId);
    }

    @Override
    public List<CsPersonalQuickReply> selectList(CsPersonalQuickReply query) {
        return List.of();
    }

    /**
     * 查询个人快捷回复详情
     */
    @Override
    public CsPersonalQuickReply selectById(Long replyId) {
        return csPersonalQuickReplyMapper.selectById(replyId);
    }

    /**
     * 新增个人快捷回复
     * 【修复】设置 status 默认值，防止 Column 'status' cannot be null
     */
    @Override
    public int insert(CsPersonalQuickReply reply) {
        // ========== 修复: 设置默认值 ==========
        if (reply.getStatus() == null) {
            reply.setStatus("0"); // 默认正常状态
        }
        if (reply.getSortOrder() == null) {
            reply.setSortOrder(0);
        }
        // =====================================
        return csPersonalQuickReplyMapper.insert(reply);
    }

    /**
     * 修改个人快捷回复
     */
    @Override
    public int update(CsPersonalQuickReply reply) {
        reply.setUpdateBy(SecurityUtils.getUsername());
        return csPersonalQuickReplyMapper.update(reply);
    }

    /**
     * 删除单个个人快捷回复
     */
    @Override
    public int deleteById(Long replyId) {
        return csPersonalQuickReplyMapper.deleteById(replyId);
    }

    /**
     * 批量删除个人快捷回复
     */
    @Override
    public int deleteByIds(Long[] replyIds) {
        return csPersonalQuickReplyMapper.deleteByIds(replyIds);
    }
}

