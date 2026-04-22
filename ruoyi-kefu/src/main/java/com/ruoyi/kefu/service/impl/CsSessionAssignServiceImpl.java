package com.ruoyi.kefu.service.impl;

import com.ruoyi.kefu.domain.CsMessage;
import com.ruoyi.kefu.domain.CsSession;
import com.ruoyi.kefu.service.ICsAgentStatusService;
import com.ruoyi.kefu.service.ICsMessageService;
import com.ruoyi.kefu.service.ICsSessionAssignService;
import com.ruoyi.kefu.service.ICsSessionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 会话分配Service实现
 *
 * 分配策略：
 *   第一优先级：从「在线」(status=0) 客服中，选取当前进行中会话数最少的客服
 *   第二优先级：所有在线客服都满了，从「忙碌」(status=1) 客服中选取会话数最少的
 *   无可用客服：返回null，会话保持等待状态(status=0)
 */
@Service
public class CsSessionAssignServiceImpl implements ICsSessionAssignService {

    private static final Logger log = LoggerFactory.getLogger(CsSessionAssignServiceImpl.class);

    @Autowired
    private ICsAgentStatusService agentStatusService;

    @Lazy
    @Autowired
    private ICsSessionService csSessionService;

    @Lazy
    @Autowired(required = false)
    private ICsMessageService csMessageService;

    @Autowired(required = false)
    private SimpMessagingTemplate messagingTemplate;

    /**
     * 为会话分配客服
     */
    @Override
    public Long assignAgent(CsSession session) {
        int maxConcurrent = agentStatusService.getMaxConcurrent();

        // 第一优先级：从在线客服中选取
        Set<Long> onlineAgents = agentStatusService.getOnlineAgents();
        Long agentId = selectLeastBusyAgent(onlineAgents, maxConcurrent);

        if (agentId != null) {
            log.info("会话[{}]分配给在线客服[{}]", session.getSessionId(), agentId);
            return agentId;
        }

        // 第二优先级：从忙碌客服中选取（允许更高的并发数）
        Set<Long> busyAgents = agentStatusService.getBusyAgents();
        agentId = selectLeastBusyAgent(busyAgents, maxConcurrent * 2);

        if (agentId != null) {
            log.info("会话[{}]分配给忙碌客服[{}]", session.getSessionId(), agentId);
            return agentId;
        }

        // 无可用客服
        log.info("会话[{}]无可用客服，进入等待队列", session.getSessionId());
        return null;
    }

    /**
     * 处理等待队列
     * 当有客服上线时触发，依次为等待中的会话分配客服
     */
    @Override
    public void processWaitingQueue() {
        // 查询所有等待中的会话，按创建时间排序（先来先服务）
        CsSession query = new CsSession();
        query.setStatus("0"); // 等待中
        List<CsSession> waitingList = csSessionService.selectCsSessionList(query);

        if (waitingList == null || waitingList.isEmpty()) {
            return;
        }

        log.info("开始处理等待队列，当前等待会话数: {}", waitingList.size());

        for (CsSession session : waitingList) {
            Long agentId = assignAgent(session);

            if (agentId == null) {
                // 没有可用客服了，停止分配
                log.info("无可用客服，停止队列处理，剩余等待: {}", waitingList.size());
                break;
            }

            // 分配成功，更新会话状态
            doAssignSession(session, agentId);
        }
    }

    /**
     * 执行会话分配（更新会话、记录消息、通知双方）
     *
     * @param session 待分配的会话
     * @param agentId 分配到的客服ID
     */
    private void doAssignSession(CsSession session, Long agentId) {
        // 1. 更新会话信息
        session.setCsUserId(agentId);
        session.setStatus("1"); // 进行中
        session.setStartTime(new Date());
        csSessionService.updateCsSession(session);

        // 2. 在客服的活跃会话集合中添加记录
        agentStatusService.addActiveSession(agentId, session.getSessionId());

        // 3. 添加系统消息
        if (csMessageService != null) {
            try {
                CsMessage sysMsg = new CsMessage();
                sysMsg.setSessionId(session.getSessionId());
                sysMsg.setSenderId(0L);
                sysMsg.setSenderName("系统");
                sysMsg.setSenderType("2"); // 系统消息
                sysMsg.setContentType("0"); // 文本
                sysMsg.setContent("系统分配客服 " + session.getCsUserName() + " 为您服务");
                sysMsg.setIsRead("0");
                csMessageService.insertCsMessage(sysMsg);
            } catch (Exception e) {
                log.warn("添加分配系统消息失败: {}", e.getMessage());
            }
        }

        // 4. 通过 WebSocket 通知客服端和访客端
        notifySessionAssigned(session);

        log.info("会话[{}]已分配给客服[{}]", session.getSessionId(), agentId);
    }

    /**
     * 从候选客服中选出当前会话数最少且未超限的客服
     *
     * @param candidates   候选客服ID集合
     * @param maxSessions  最大允许会话数
     * @return 最适合的客服ID，null表示无可用
     */
    private Long selectLeastBusyAgent(Set<Long> candidates, int maxSessions) {
        if (candidates == null || candidates.isEmpty()) {
            return null;
        }

        Long bestAgent = null;
        int minSessionCount = Integer.MAX_VALUE;

        for (Long agentId : candidates) {
            int count = agentStatusService.getActiveSessionCount(agentId);
            if (count < maxSessions && count < minSessionCount) {
                minSessionCount = count;
                bestAgent = agentId;
            }
        }

        return bestAgent;
    }

    /**
     * 通过 WebSocket 通知会话已分配
     */
    private void notifySessionAssigned(CsSession session) {
        if (messagingTemplate == null) {
            return;
        }
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("type", "SESSION_ASSIGNED");
            payload.put("sessionId", session.getSessionId());
            payload.put("userId", session.getUserId());
            payload.put("userName", session.getUserName());
            payload.put("csUserId", session.getCsUserId());
            payload.put("csUserName", session.getCsUserName());

            // 通知客服
            messagingTemplate.convertAndSend(
                "/topic/agent/" + session.getCsUserId(),
                payload
            );
            // 通知访客
            messagingTemplate.convertAndSend(
                "/topic/visitor/" + session.getUserId(),
                payload
            );
        } catch (Exception e) {
            log.warn("WebSocket通知失败: {}", e.getMessage());
        }
    }
}
