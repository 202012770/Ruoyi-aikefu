package com.ruoyi.kefu.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.kefu.domain.CsAgentConfig;
import com.ruoyi.kefu.domain.CsPersonalQuickReply;
import com.ruoyi.kefu.service.ICsAgentConfigService;
import com.ruoyi.kefu.service.ICsPersonalQuickReplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 个人会话设置Controller
 * 包含：个人快捷回复管理、客服状态切换
 */
@RestController
@RequestMapping("/customer/personal")
public class CsPersonalController extends BaseController {

    @Autowired
    private ICsPersonalQuickReplyService personalReplyService;

    @Autowired
    private ICsAgentConfigService agentConfigService;

    // ==================== 个人快捷回复 ====================

    @GetMapping("/quickReply/list")
    public AjaxResult listMyQuickReply() {
        Long userId = SecurityUtils.getUserId();
        return success(personalReplyService.selectByUserId(userId));
    }

    @GetMapping("/quickReply/{replyId}")
    public AjaxResult getQuickReply(@PathVariable Long replyId) {
        return success(personalReplyService.selectById(replyId));
    }

    @Log(title = "个人快捷回复", businessType = BusinessType.INSERT)
    @PostMapping("/quickReply")
    public AjaxResult addQuickReply(@RequestBody CsPersonalQuickReply reply) {
        reply.setUserId(SecurityUtils.getUserId());
        reply.setCreateBy(SecurityUtils.getUsername());
        return toAjax(personalReplyService.insert(reply));
    }

    @Log(title = "个人快捷回复", businessType = BusinessType.UPDATE)
    @PutMapping("/quickReply")
    public AjaxResult editQuickReply(@RequestBody CsPersonalQuickReply reply) {
        return toAjax(personalReplyService.update(reply));
    }

    @Log(title = "个人快捷回复", businessType = BusinessType.DELETE)
    @DeleteMapping("/quickReply/{replyIds}")
    public AjaxResult deleteQuickReply(@PathVariable Long[] replyIds) {
        return toAjax(personalReplyService.deleteByIds(replyIds));
    }

    // ==================== 客服状态切换 ====================

    /**
     * 获取当前客服状态
     * 状态：0=在线  1=忙碌  2=离线  3=离开
     */
    @GetMapping("/status")
    public AjaxResult getMyStatus() {
        Long userId = SecurityUtils.getUserId();
        CsAgentConfig config = agentConfigService.selectCsAgentConfigById(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("status", config != null ? config.getStatus() : "0");
        result.put("statusLabel", getStatusLabel(config != null ? config.getStatus() : "0"));
        return success(result);
    }

    /**
     * 切换客服状态
     */
    @Log(title = "客服状态切换", businessType = BusinessType.UPDATE)
    @PutMapping("/status/{status}")
    public AjaxResult changeStatus(@PathVariable String status) {
        Long userId = SecurityUtils.getUserId();
        CsAgentConfig config = agentConfigService.selectCsAgentConfigById(userId);
        if (config == null) {
            // 首次设置，自动创建坐席配置
            config = new CsAgentConfig();
            config.setAgentId(userId);
            config.setMaxSessions(5);
            config.setPriorityLevel(1);
            config.setStatus(status);
            config.setCreateBy(SecurityUtils.getUsername());
            agentConfigService.insertCsAgentConfig(config);
        } else {
            config.setStatus(status);
            agentConfigService.updateCsAgentConfig(config);
        }
        return success("状态已切换为：" + getStatusLabel(status));
    }

    /**
     * 获取所有可用状态列表
     */
    @GetMapping("/statusOptions")
    public AjaxResult getStatusOptions() {
        List<Map<String, String>> options = List.of(
            Map.of("value", "0", "label", "在线", "color", "#67c23a", "desc", "可以随时接收和回应咨询"),
            Map.of("value", "1", "label", "忙碌", "color", "#e6a23c", "desc", "正在处理咨询，请等待片刻"),
            Map.of("value", "2", "label", "离线", "color", "#909399", "desc", "不在线，无法接收咨询"),
            Map.of("value", "3", "label", "离开", "color", "#f56c6c", "desc", "已经离开或下班")
        );
        return success(options);
    }

    private String getStatusLabel(String status) {
        switch (status) {
            case "0": return "在线";
            case "1": return "忙碌";
            case "2": return "离线";
            case "3": return "离开";
            default: return "未知";
        }
    }
}
