package com.ruoyi.kefu.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.kefu.domain.CsMessage;
import com.ruoyi.kefu.service.ICsMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 访客接口Controller（无需登录即可访问）
 * 在 SecurityConfig 中已放行 /api/visitor/**
 */
@RestController
@RequestMapping("/api/visitor")
public class CsVisitorController extends BaseController {

    @Autowired
    private ICsMessageService csMessageService;

    /**
     * 获取会话历史消息（访客端使用）
     */
    @GetMapping("/messages/{sessionId}")
    public AjaxResult getMessages(@PathVariable("sessionId") Long sessionId) {
        List<CsMessage> messages = csMessageService.selectMessagesBySessionId(sessionId);
        return success(messages);
    }
}
