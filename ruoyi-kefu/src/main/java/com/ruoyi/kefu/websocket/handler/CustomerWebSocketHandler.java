package com.ruoyi.kefu.websocket.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.kefu.assignment.AssignmentEngine;
import com.ruoyi.kefu.assignment.AssignmentStrategy;
import com.ruoyi.kefu.domain.ChatMessage;
import com.ruoyi.kefu.domain.CsMessage;
import com.ruoyi.kefu.domain.CsSession;
import com.ruoyi.kefu.mq.CsMessageProducer;
import com.ruoyi.kefu.redis.CsRedisService;
import com.ruoyi.kefu.service.ICsMessageService;
import com.ruoyi.kefu.service.ICsRatingConfigService;
import com.ruoyi.kefu.service.ICsSessionService;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.system.service.ISysUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 增强版客服WebSocket处理器 V2
 *
 * 集成：Redis状态管理 + RabbitMQ异步消息持久化 + 自动分配 + 排队 + 邀评
 */
@Component
public class CustomerWebSocketHandler implements WebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(CustomerWebSocketHandler.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** 本机客服连接池（WebSocketSession 不能存Redis，只能存本地） */
    private static final Map<Long, WebSocketSession> csSessionMap = new ConcurrentHashMap<>();
    /** 本机访客连接池 */
    private static final Map<Long, WebSocketSession> visitorSessionMap = new ConcurrentHashMap<>();
    /** 访客→会话映射 */
    private static final Map<Long, Long> visitorSessionIdMap = new ConcurrentHashMap<>();

    @Autowired private ICsSessionService csSessionService;
    @Autowired private ICsMessageService csMessageService;
    @Autowired private AssignmentEngine assignmentEngine;
    @Autowired private CsRedisService redisService;
    @Autowired private CsMessageProducer messageProducer;
    @Autowired private ICsRatingConfigService ratingConfigService;
    @Autowired(required = false) private ISysUserService userService;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Long userId = (Long) session.getAttributes().get("userId");
        String userName = (String) session.getAttributes().get("userName");
        String userType = (String) session.getAttributes().get("userType");

        if ("customer".equals(userType)) {
            csSessionMap.put(userId, session);
            assignmentEngine.agentOnline(userId);
            log.info("客服上线: userId={}, userName={}, 在线客服={}", userId, userName, csSessionMap.size());
            sendWaitingList(session);
            tryAutoAssignAll();
        } else {
            visitorSessionMap.put(userId, session);
            log.info("访客上线: userId={}, userName={}, 在线访客={}", userId, userName, visitorSessionMap.size());
        }
    }

    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
        if (message instanceof TextMessage) {
            ChatMessage chatMsg = objectMapper.readValue(((TextMessage) message).getPayload(), ChatMessage.class);
            switch (chatMsg.getType()) {
                case "INIT": handleInit(session, chatMsg); break;
                case "CHAT": handleChat(session, chatMsg); break;
                case "ACCEPT": handleAccept(session, chatMsg); break;
                case "CLOSE": handleClose(session, chatMsg); break;
                case "TYPING": handleTyping(session, chatMsg); break;
                case "INVITE_RATE": handleInviteRate(session, chatMsg); break;
                case "RATE": handleRate(session, chatMsg); break;
                default: log.warn("未知消息类型: {}", chatMsg.getType());
            }
        }
    }

    private void handleInit(WebSocketSession session, ChatMessage chatMsg) throws Exception {
        Long userId = (Long) session.getAttributes().get("userId");
        String userName = (String) session.getAttributes().get("userName");

        if (assignmentEngine.isQueueFull()) {
            sendSysMsg(session, "QUEUE_FULL", null, "当前咨询人数较多，请稍后再试。");
            return;
        }

        CsSession csSession = csSessionService.createSession(userId, userName);
        visitorSessionIdMap.put(userId, csSession.getSessionId());

        String welcome = assignmentEngine.isAutoWelcome() ? assignmentEngine.getWelcomeMessage() : "您好，正在为您分配客服...";
        ChatMessage resp = new ChatMessage();
        resp.setType("INIT"); resp.setSessionId(csSession.getSessionId());
        resp.setSessionNo(csSession.getSessionNo()); resp.setContent(welcome);
        resp.setSenderType("2"); resp.setSenderName("系统"); resp.setTimestamp(formatNow());
        sendMsg(session, resp);

        saveMessageViaMQ(csSession.getSessionId(), 0L, "系统", "2", "0", "访客 " + userName + " 发起了咨询");

        Long agentId = assignmentEngine.tryAssign();
        if (agentId != null) {
            doAutoAssign(csSession.getSessionId(), agentId);
        } else {
            assignmentEngine.addToQueue(csSession.getSessionId());
            sendQueueInfo(session, csSession.getSessionId());
            notifyAllCs();
        }
    }

    private void doAutoAssign(Long sessionId, Long agentId) throws Exception {
        String agentName = "客服" + agentId;
        if (userService != null) { SysUser u = userService.selectUserById(agentId); if (u != null) agentName = u.getNickName(); }
        csSessionService.acceptSession(sessionId, agentId, agentName);
        assignmentEngine.increaseLoad(agentId);
        assignmentEngine.removeFromQueue(sessionId);

        CsSession cs = csSessionService.selectCsSessionById(sessionId);
        if (cs == null) return;
        saveMessageViaMQ(sessionId, 0L, "系统", "2", "0", "系统分配客服 " + agentName + " 为您服务");

        sendSysMsg(visitorSessionMap.get(cs.getUserId()), "ACCEPTED", sessionId, "客服 " + agentName + " 已接入，请描述您的问题。");

        ChatMessage csNotify = new ChatMessage();
        csNotify.setType("ACCEPT_OK"); csNotify.setSessionId(sessionId);
        csNotify.setSessionNo(cs.getSessionNo()); csNotify.setSenderName(cs.getUserName());
        csNotify.setSenderId(cs.getUserId()); csNotify.setContent("系统分配了访客 " + cs.getUserName());
        csNotify.setTimestamp(formatNow());
        WebSocketSession csWs = csSessionMap.get(agentId);
        if (csWs != null && csWs.isOpen()) sendMsg(csWs, csNotify);

        notifyAllCs();
        log.info("自动分配: sessionId={}, agentId={}", sessionId, agentId);
    }

    private void tryAutoAssignAll() {
        if (AssignmentStrategy.MANUAL.getCode().equals(assignmentEngine.getAssignmentStrategyCode())) return;
        List<CsSession> waiting = csSessionService.selectWaitingSessionList();
        for (CsSession w : waiting) {
            Long agentId = assignmentEngine.tryAssign();
            if (agentId == null) break;
            try { doAutoAssign(w.getSessionId(), agentId); } catch (Exception e) { log.error("自动分配失败", e); }
        }
    }

    private void handleChat(WebSocketSession session, ChatMessage chatMsg) throws Exception {
        Long senderId = (Long) session.getAttributes().get("userId");
        String senderName = (String) session.getAttributes().get("userName");
        String userType = (String) session.getAttributes().get("userType");
        Long sessionId = chatMsg.getSessionId();
        if (sessionId == null) return;
        String senderType = "customer".equals(userType) ? "1" : "0";

        saveMessageViaMQ(sessionId, senderId, senderName, senderType, "0", chatMsg.getContent());

        CsSession cs = csSessionService.selectCsSessionById(sessionId);
        if (cs == null) return;

        ChatMessage fwd = new ChatMessage();
        fwd.setType("CHAT"); fwd.setSessionId(sessionId); fwd.setSenderId(senderId);
        fwd.setSenderName(senderName); fwd.setSenderType(senderType);
        fwd.setContent(chatMsg.getContent()); fwd.setContentType(chatMsg.getContentType() != null ? chatMsg.getContentType() : "0");
        fwd.setTimestamp(formatNow());

        if ("customer".equals(userType)) {
            WebSocketSession vWs = visitorSessionMap.get(cs.getUserId());
            if (vWs != null && vWs.isOpen()) sendMsg(vWs, fwd);
        } else {
            if (cs.getCsUserId() != null) {
                WebSocketSession cWs = csSessionMap.get(cs.getCsUserId());
                if (cWs != null && cWs.isOpen()) sendMsg(cWs, fwd);
            }
        }
        fwd.setType("CHAT_ACK");
        sendMsg(session, fwd);
    }

    private void handleAccept(WebSocketSession session, ChatMessage chatMsg) throws Exception {
        Long csUserId = (Long) session.getAttributes().get("userId");
        String csUserName = (String) session.getAttributes().get("userName");
        Long sessionId = chatMsg.getSessionId();
        int max = assignmentEngine.getMaxSessionsPerAgent();
        if (assignmentEngine.getAgentLoad(csUserId) >= max) {
            sendSysMsg(session, "ERROR", null, "您当前服务会话数已达上限（" + max + "）。");
            return;
        }
        csSessionService.acceptSession(sessionId, csUserId, csUserName);
        assignmentEngine.increaseLoad(csUserId);
        assignmentEngine.removeFromQueue(sessionId);

        CsSession cs = csSessionService.selectCsSessionById(sessionId);
        if (cs == null) return;
        saveMessageViaMQ(sessionId, 0L, "系统", "2", "0", "客服 " + csUserName + " 已接入");

        sendSysMsg(visitorSessionMap.get(cs.getUserId()), "ACCEPTED", sessionId, "客服 " + csUserName + " 已接入，请描述您的问题。");

        ChatMessage csNotify = new ChatMessage();
        csNotify.setType("ACCEPT_OK"); csNotify.setSessionId(sessionId);
        csNotify.setSessionNo(cs.getSessionNo()); csNotify.setSenderName(cs.getUserName());
        csNotify.setSenderId(cs.getUserId()); csNotify.setContent("已接入访客 " + cs.getUserName());
        csNotify.setTimestamp(formatNow());
        sendMsg(session, csNotify);
        notifyAllCs();
        updateAllQueueInfo();
    }

    private void handleClose(WebSocketSession session, ChatMessage chatMsg) throws Exception {
        Long sessionId = chatMsg.getSessionId();
        String userName = (String) session.getAttributes().get("userName");
        CsSession cs = csSessionService.selectCsSessionById(sessionId);
        if (cs == null) return;
        if (cs.getCsUserId() != null) assignmentEngine.decreaseLoad(cs.getCsUserId());
        csSessionService.closeSession(sessionId);
        assignmentEngine.removeFromQueue(sessionId);
        saveMessageViaMQ(sessionId, 0L, "系统", "2", "0", userName + " 结束了会话");

        ChatMessage closeMsg = new ChatMessage();
        closeMsg.setType("CLOSED"); closeMsg.setSessionId(sessionId);
        closeMsg.setContent("会话已结束，感谢您的咨询。");
        closeMsg.setSenderType("2"); closeMsg.setSenderName("系统"); closeMsg.setTimestamp(formatNow());

        WebSocketSession vWs = visitorSessionMap.get(cs.getUserId());
        if (vWs != null && vWs.isOpen()) sendMsg(vWs, closeMsg);
        if (cs.getCsUserId() != null) {
            WebSocketSession cWs = csSessionMap.get(cs.getCsUserId());
            if (cWs != null && cWs.isOpen()) sendMsg(cWs, closeMsg);
        }
        visitorSessionIdMap.remove(cs.getUserId());
        notifyAllCs();

        // 自动邀评
        boolean autoInvite = "1".equals(ratingConfigService.getConfigValue("rating.auto_invite"));
        if (autoInvite && vWs != null && vWs.isOpen()) {
            sendRatingInvite(vWs, sessionId);
        }

        tryAutoAssignAll();
        updateAllQueueInfo();
    }

    /**
     * 客服手动邀评
     */
    private void handleInviteRate(WebSocketSession session, ChatMessage chatMsg) throws Exception {
        Long sessionId = chatMsg.getSessionId();
        CsSession cs = csSessionService.selectCsSessionById(sessionId);
        if (cs == null) return;
        WebSocketSession vWs = visitorSessionMap.get(cs.getUserId());
        if (vWs != null && vWs.isOpen()) {
            sendRatingInvite(vWs, sessionId);
            sendSysMsg(session, "SYSTEM", sessionId, "已向访客发送评价邀请");
        }
    }

    /**
     * 访客提交评价
     */
    private void handleRate(WebSocketSession session, ChatMessage chatMsg) throws Exception {
        Long sessionId = chatMsg.getSessionId();
        if (sessionId == null) return;
        try {
            // content 格式: {"rating":5,"comment":"很好"}
            Map<String, Object> rateData = objectMapper.readValue(chatMsg.getContent(), Map.class);
            Integer rating = (Integer) rateData.get("rating");
            String comment = (String) rateData.getOrDefault("comment", "");
            csSessionService.rateSession(sessionId, rating, comment);
            saveMessageViaMQ(sessionId, 0L, "系统", "2", "0", "访客评价：" + rating + "星 - " + comment);

            String thankMsg = ratingConfigService.getConfigValue("rating.thank_message");
            sendSysMsg(session, "RATE_OK", sessionId, thankMsg != null ? thankMsg : "感谢您的评价！");

            // 通知客服
            CsSession cs = csSessionService.selectCsSessionById(sessionId);
            if (cs != null && cs.getCsUserId() != null) {
                WebSocketSession cWs = csSessionMap.get(cs.getCsUserId());
                if (cWs != null && cWs.isOpen()) {
                    sendSysMsg(cWs, "VISITOR_RATED", sessionId, "访客评价了 " + rating + " 星：" + comment);
                }
            }
        } catch (Exception e) {
            log.error("处理评价失败", e);
        }
    }

    private void sendRatingInvite(WebSocketSession session, Long sessionId) throws IOException {
        String maxStars = ratingConfigService.getConfigValue("rating.max_stars");
        String labels = ratingConfigService.getConfigValue("rating.labels");
        String inviteMsg = ratingConfigService.getConfigValue("rating.invite_message");
        String requireComment = ratingConfigService.getConfigValue("rating.require_comment");

        Map<String, Object> ratingConfig = new HashMap<>();
        ratingConfig.put("maxStars", maxStars != null ? Integer.parseInt(maxStars) : 5);
        ratingConfig.put("labels", labels != null ? labels : "非常不满意,不满意,一般,满意,非常满意");
        ratingConfig.put("requireComment", "1".equals(requireComment));
        ratingConfig.put("inviteMessage", inviteMsg != null ? inviteMsg : "请对本次服务进行评价");

        ChatMessage msg = new ChatMessage();
        msg.setType("INVITE_RATE"); msg.setSessionId(sessionId);
        msg.setContent(objectMapper.writeValueAsString(ratingConfig));
        msg.setSenderType("2"); msg.setSenderName("系统"); msg.setTimestamp(formatNow());
        sendMsg(session, msg);
    }

    private void handleTyping(WebSocketSession session, ChatMessage chatMsg) throws Exception {
        String userType = (String) session.getAttributes().get("userType");
        Long sessionId = chatMsg.getSessionId();
        CsSession cs = csSessionService.selectCsSessionById(sessionId);
        if (cs == null) return;
        ChatMessage t = new ChatMessage(); t.setType("TYPING"); t.setSessionId(sessionId);
        t.setSenderName((String) session.getAttributes().get("userName"));
        if ("customer".equals(userType)) {
            WebSocketSession vWs = visitorSessionMap.get(cs.getUserId());
            if (vWs != null && vWs.isOpen()) sendMsg(vWs, t);
        } else if (cs.getCsUserId() != null) {
            WebSocketSession cWs = csSessionMap.get(cs.getCsUserId());
            if (cWs != null && cWs.isOpen()) sendMsg(cWs, t);
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable ex) { log.error("WS传输错误: {}", session.getId(), ex); }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        Long userId = (Long) session.getAttributes().get("userId");
        String userType = (String) session.getAttributes().get("userType");
        String userName = (String) session.getAttributes().get("userName");
        if ("customer".equals(userType)) {
            csSessionMap.remove(userId);
            assignmentEngine.agentOffline(userId);
            log.info("客服下线: userId={}", userId);
        } else {
            visitorSessionMap.remove(userId);
            Long sessionId = visitorSessionIdMap.remove(userId);
            if (sessionId != null) {
                CsSession cs = csSessionService.selectCsSessionById(sessionId);
                if (cs != null && !"2".equals(cs.getStatus())) {
                    if (cs.getCsUserId() != null) assignmentEngine.decreaseLoad(cs.getCsUserId());
                    csSessionService.closeSession(sessionId);
                    assignmentEngine.removeFromQueue(sessionId);
                    saveMessageViaMQ(sessionId, 0L, "系统", "2", "0", "访客已离开，会话自动关闭");
                    if (cs.getCsUserId() != null) {
                        WebSocketSession cWs = csSessionMap.get(cs.getCsUserId());
                        if (cWs != null && cWs.isOpen())
                            sendSysMsg(cWs, "CLOSED", sessionId, "访客 " + userName + " 已离开，会话自动关闭。");
                    }
                    notifyAllCs(); tryAutoAssignAll(); updateAllQueueInfo();
                }
            }
        }
    }

    @Override public boolean supportsPartialMessages() { return false; }

    // ==================== 工具方法 ====================

    private void sendMsg(WebSocketSession session, ChatMessage msg) throws IOException {
        if (session != null && session.isOpen()) {
            synchronized (session) { session.sendMessage(new TextMessage(objectMapper.writeValueAsString(msg))); }
        }
    }

    private void sendSysMsg(WebSocketSession session, String type, Long sessionId, String content) throws IOException {
        if (session == null || !session.isOpen()) return;
        ChatMessage m = new ChatMessage();
        m.setType(type); m.setSessionId(sessionId); m.setContent(content);
        m.setSenderType("2"); m.setSenderName("系统"); m.setTimestamp(formatNow());
        sendMsg(session, m);
    }

    /**
     * 通过 RabbitMQ 异步保存消息（关键性能优化）
     * 如果MQ不可用，降级为同步写入
     */
    private void saveMessageViaMQ(Long sessionId, Long senderId, String senderName,
                                   String senderType, String contentType, String content) {
        try {
            messageProducer.sendMessage(sessionId, senderId, senderName, senderType, contentType, content);
        } catch (Exception e) {
            log.warn("[MQ降级] MQ不可用，同步写入: sessionId={}", sessionId);
            CsMessage msg = new CsMessage();
            msg.setSessionId(sessionId); msg.setSenderId(senderId); msg.setSenderName(senderName);
            msg.setSenderType(senderType); msg.setContentType(contentType); msg.setContent(content);
            msg.setIsRead("0");
            csMessageService.insertCsMessage(msg);
        }
    }

    private void sendWaitingList(WebSocketSession session) throws IOException {
        List<CsSession> list = csSessionService.selectWaitingSessionList();
        ChatMessage m = new ChatMessage(); m.setType("WAITING_LIST");
        m.setContent(objectMapper.writeValueAsString(list)); m.setTimestamp(formatNow());
        sendMsg(session, m);
    }

    private void notifyAllCs() {
        try {
            List<CsSession> list = csSessionService.selectWaitingSessionList();
            String json = objectMapper.writeValueAsString(list);
            for (WebSocketSession ws : csSessionMap.values()) {
                if (ws.isOpen()) { ChatMessage m = new ChatMessage(); m.setType("WAITING_LIST"); m.setContent(json); m.setTimestamp(formatNow()); sendMsg(ws, m); }
            }
        } catch (IOException e) { log.error("通知客服失败", e); }
    }

    private void sendQueueInfo(WebSocketSession session, Long sessionId) throws IOException {
        Map<String, Object> info = assignmentEngine.getQueueInfo(sessionId);
        ChatMessage m = new ChatMessage(); m.setType("QUEUE_INFO"); m.setSessionId(sessionId);
        m.setContent(objectMapper.writeValueAsString(info)); m.setSenderType("2"); m.setSenderName("系统"); m.setTimestamp(formatNow());
        sendMsg(session, m);
    }

    private void updateAllQueueInfo() {
        List<CsSession> waiting = csSessionService.selectWaitingSessionList();
        for (CsSession w : waiting) {
            WebSocketSession vWs = visitorSessionMap.get(w.getUserId());
            if (vWs != null && vWs.isOpen()) { try { sendQueueInfo(vWs, w.getSessionId()); } catch (IOException e) { /* ignore */ } }
        }
    }

    private String formatNow() { return LocalDateTime.now().format(FORMATTER); }
    public static int getOnlineCustomerServiceCount() { return csSessionMap.size(); }
    public static int getOnlineVisitorCount() { return visitorSessionMap.size(); }
}
