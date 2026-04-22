package com.ruoyi.kefu.assignment;

import com.ruoyi.kefu.domain.CsAgentConfig;
import com.ruoyi.kefu.domain.CsSession;
import com.ruoyi.kefu.redis.CsRedisService;
import com.ruoyi.kefu.service.ICsAgentConfigService;
import com.ruoyi.kefu.service.ICsAssignmentConfigService;
import com.ruoyi.kefu.service.ICsSessionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 客服分配引擎（基于 Redis 的状态管理）
 */
@Service
public class AssignmentEngine {

    private static final Logger log = LoggerFactory.getLogger(AssignmentEngine.class);

    @Autowired private ICsAssignmentConfigService configService;
    @Autowired private ICsAgentConfigService agentConfigService;
    @Autowired private ICsSessionService sessionService;
    @Autowired private CsRedisService redisService;

    private static final AtomicInteger roundRobinCounter = new AtomicInteger(0);

    public void agentOnline(Long agentId) {
        redisService.agentOnline(agentId);
        List<CsSession> active = sessionService.selectActiveSessionsByCsUserId(agentId);
        redisService.setAgentLoad(agentId, active.size());
        log.info("客服上线: agentId={}, 当前负载={}", agentId, active.size());
    }

    public void agentOffline(Long agentId) {
        redisService.agentOffline(agentId);
    }

    public void increaseLoad(Long agentId) { redisService.incrementAgentLoad(agentId); }
    public void decreaseLoad(Long agentId) { redisService.decrementAgentLoad(agentId); }
    public int getAgentLoad(Long agentId) { return redisService.getAgentLoad(agentId); }
    public int getOnlineAgentCount() { return redisService.getOnlineAgentCount(); }
    public Set<Long> getOnlineAgentIds() { return redisService.getOnlineAgentIds(); }

    public void addToQueue(Long sessionId) { redisService.addToQueue(sessionId); }
    public void removeFromQueue(Long sessionId) { redisService.removeFromQueue(sessionId); }

    /**
     * 尝试自动分配一个客服
     */
    public Long tryAssign() {
        String strategyCode = getAssignmentStrategyCode();
        if (AssignmentStrategy.MANUAL.getCode().equals(strategyCode)) return null;
        int maxPerAgent = getMaxSessionsPerAgent();
        List<Long> available = getAvailableAgents(maxPerAgent);
        if (available.isEmpty()) return null;
        AssignmentStrategy strategy = AssignmentStrategy.fromCode(strategyCode);
        switch (strategy) {
            case ROUND_ROBIN: return available.get(roundRobinCounter.getAndIncrement() % available.size());
            case LEAST_LOADED: return available.stream().min(Comparator.comparingInt(this::getAgentLoad)).orElse(null);
            case RANDOM: return available.get(new Random().nextInt(available.size()));
            default: return null;
        }
    }

    private List<Long> getAvailableAgents(int globalMax) {
        List<Long> available = new ArrayList<>();
        for (Long agentId : redisService.getOnlineAgentIds()) {
            int max = globalMax;
            CsAgentConfig ac = agentConfigService.selectCsAgentConfigById(agentId);
            if (ac != null && ac.getMaxSessions() != null) max = ac.getMaxSessions();
            if (ac != null && "1".equals(ac.getStatus())) continue;
            if (getAgentLoad(agentId) < max) available.add(agentId);
        }
        available.sort((a, b) -> {
            CsAgentConfig ca = agentConfigService.selectCsAgentConfigById(a);
            CsAgentConfig cb = agentConfigService.selectCsAgentConfigById(b);
            int pa = (ca != null && ca.getPriorityLevel() != null) ? ca.getPriorityLevel() : 1;
            int pb = (cb != null && cb.getPriorityLevel() != null) ? cb.getPriorityLevel() : 1;
            return Integer.compare(pb, pa);
        });
        return available;
    }

    public Map<String, Object> getQueueInfo(Long sessionId) {
        Map<String, Object> info = new HashMap<>();
        int position = redisService.getQueuePosition(sessionId);
        int totalWaiting = redisService.getQueueSize();
        int onlineCount = Math.max(redisService.getOnlineAgentCount(), 1);
        int avgSeconds = getAvgServiceSeconds();
        int estimatedWait = (int) Math.ceil((double) position / onlineCount * avgSeconds);
        info.put("queuePosition", position);
        info.put("estimatedWaitSeconds", estimatedWait);
        info.put("totalWaiting", totalWaiting);
        info.put("onlineAgentCount", onlineCount);
        return info;
    }

    public boolean isQueueFull() {
        return redisService.getQueueSize() >= getMaxQueueSize();
    }

    // 配置读取
    public String getAssignmentStrategyCode() { String v = configService.getConfigValue("assignment.strategy"); return v != null ? v : "MANUAL"; }
    public int getMaxSessionsPerAgent() { try { return Integer.parseInt(configService.getConfigValue("assignment.max_sessions_per_agent")); } catch (Exception e) { return 5; } }
    public int getMaxQueueSize() { try { return Integer.parseInt(configService.getConfigValue("assignment.max_queue_size")); } catch (Exception e) { return 100; } }
    public int getAvgServiceSeconds() { try { return Integer.parseInt(configService.getConfigValue("assignment.avg_service_seconds")); } catch (Exception e) { return 300; } }
    public boolean isAutoWelcome() { return "1".equals(configService.getConfigValue("assignment.auto_welcome")); }
    public String getWelcomeMessage() { String m = configService.getConfigValue("assignment.welcome_message"); return m != null && !m.isEmpty() ? m : "您好，欢迎咨询！"; }
}
