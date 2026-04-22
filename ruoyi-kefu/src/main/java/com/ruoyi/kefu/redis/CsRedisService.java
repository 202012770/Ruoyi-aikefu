package com.ruoyi.kefu.redis;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 客服模块 Redis 服务
 * 
 * 用途：
 * 1. 在线客服状态管理（支持多实例共享）
 * 2. 排队队列（Sorted Set，按进入时间排序）
 * 3. 客服负载跟踪
 */
@Service
public class CsRedisService {

    private static final Logger log = LoggerFactory.getLogger(CsRedisService.class);

    private static final String KEY_PREFIX = "cs:";
    private static final String ONLINE_AGENTS = KEY_PREFIX + "online_agents";       // Set
    private static final String AGENT_LOAD = KEY_PREFIX + "agent_load:";            // String per agent
    private static final String WAITING_QUEUE = KEY_PREFIX + "waiting_queue";       // Sorted Set
    private static final String SESSION_VISITOR = KEY_PREFIX + "session_visitor:";   // Hash: sessionId -> visitorUserId

    @Autowired
    private StringRedisTemplate redisTemplate;

    // ==================== 在线客服管理 ====================

    public void agentOnline(Long agentId) {
        redisTemplate.opsForSet().add(ONLINE_AGENTS, String.valueOf(agentId));
        log.info("[Redis] 客服上线: {}", agentId);
    }

    public void agentOffline(Long agentId) {
        redisTemplate.opsForSet().remove(ONLINE_AGENTS, String.valueOf(agentId));
        redisTemplate.delete(AGENT_LOAD + agentId);
        log.info("[Redis] 客服下线: {}", agentId);
    }

    public Set<Long> getOnlineAgentIds() {
        Set<String> members = redisTemplate.opsForSet().members(ONLINE_AGENTS);
        Set<Long> result = new HashSet<>();
        if (members != null) {
            for (String m : members) {
                try { result.add(Long.parseLong(m)); } catch (Exception ignored) {}
            }
        }
        return result;
    }

    public int getOnlineAgentCount() {
        Long size = redisTemplate.opsForSet().size(ONLINE_AGENTS);
        return size != null ? size.intValue() : 0;
    }

    public boolean isAgentOnline(Long agentId) {
        Boolean result = redisTemplate.opsForSet().isMember(ONLINE_AGENTS, String.valueOf(agentId));
        return Boolean.TRUE.equals(result);
    }

    // ==================== 客服负载管理 ====================

    public void setAgentLoad(Long agentId, int load) {
        redisTemplate.opsForValue().set(AGENT_LOAD + agentId, String.valueOf(load), 1, TimeUnit.HOURS);
    }

    public int getAgentLoad(Long agentId) {
        String val = redisTemplate.opsForValue().get(AGENT_LOAD + agentId);
        if (val != null) {
            try { return Integer.parseInt(val); } catch (Exception ignored) {}
        }
        return 0;
    }

    public void incrementAgentLoad(Long agentId) {
        redisTemplate.opsForValue().increment(AGENT_LOAD + agentId);
        redisTemplate.expire(AGENT_LOAD + agentId, 1, TimeUnit.HOURS);
    }

    public void decrementAgentLoad(Long agentId) {
        Long val = redisTemplate.opsForValue().decrement(AGENT_LOAD + agentId);
        if (val != null && val < 0) {
            redisTemplate.opsForValue().set(AGENT_LOAD + agentId, "0", 1, TimeUnit.HOURS);
        }
    }

    // ==================== 排队队列（Sorted Set） ====================

    public void addToQueue(Long sessionId) {
        double score = System.currentTimeMillis();
        redisTemplate.opsForZSet().add(WAITING_QUEUE, String.valueOf(sessionId), score);
        log.info("[Redis] 加入排队: sessionId={}", sessionId);
    }

    public void removeFromQueue(Long sessionId) {
        redisTemplate.opsForZSet().remove(WAITING_QUEUE, String.valueOf(sessionId));
    }

    /**
     * 获取排队位置（从1开始）
     */
    public int getQueuePosition(Long sessionId) {
        Long rank = redisTemplate.opsForZSet().rank(WAITING_QUEUE, String.valueOf(sessionId));
        return rank != null ? rank.intValue() + 1 : 0;
    }

    public int getQueueSize() {
        Long size = redisTemplate.opsForZSet().size(WAITING_QUEUE);
        return size != null ? size.intValue() : 0;
    }

    /**
     * 获取排队队列中所有会话ID（按进入时间升序）
     */
    public List<Long> getQueueSessionIds() {
        Set<String> members = redisTemplate.opsForZSet().range(WAITING_QUEUE, 0, -1);
        List<Long> result = new ArrayList<>();
        if (members != null) {
            for (String m : members) {
                try { result.add(Long.parseLong(m)); } catch (Exception ignored) {}
            }
        }
        return result;
    }
}
