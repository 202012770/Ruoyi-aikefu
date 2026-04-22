package com.ruoyi.kefu.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.kefu.domain.CsMessage;
import com.ruoyi.kefu.domain.CsSession;
import com.ruoyi.kefu.service.ICsMessageService;
import com.ruoyi.kefu.service.ICsSessionService;
import com.ruoyi.kefu.websocket.handler.CustomerWebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 客服工作台Controller
 */
@RestController
@RequestMapping("/customer/workspace")
public class CsWorkspaceController extends BaseController {

    @Autowired
    private ICsSessionService csSessionService;

    @Autowired
    private ICsMessageService csMessageService;

    /**
     * 获取会话的历史消息
     */
    @GetMapping("/messages/{sessionId}")
    public AjaxResult getMessages(@PathVariable("sessionId") Long sessionId) {
        List<CsMessage> messages = csMessageService.selectMessagesBySessionId(sessionId);
        return success(messages);
    }

    /**
     * 获取客服的活跃会话列表
     */
    @GetMapping("/activeSessions")
    public AjaxResult getActiveSessions() {
        Long userId = SecurityUtils.getUserId();
        List<CsSession> sessions = csSessionService.selectActiveSessionsByCsUserId(userId);
        return success(sessions);
    }

    /**
     * 获取工作台统计数据
     */
    @GetMapping("/stats")
    public AjaxResult getStats() {
        Map<String, Object> stats = new HashMap<>();
        Long userId = SecurityUtils.getUserId();
        stats.put("waitingCount", csSessionService.countWaitingSessions());
        stats.put("todayCount", csSessionService.countTodaySessions());
        stats.put("onlineCsCount", CustomerWebSocketHandler.getOnlineCustomerServiceCount());
        stats.put("onlineVisitorCount", CustomerWebSocketHandler.getOnlineVisitorCount());
        stats.put("activeCount", csSessionService.selectActiveSessionsByCsUserId(userId).size());
        return success(stats);
    }
}
