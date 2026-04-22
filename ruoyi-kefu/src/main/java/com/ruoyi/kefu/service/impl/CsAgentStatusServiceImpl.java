package com.ruoyi.kefu.service.impl;

import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.kefu.service.ICsAgentStatusService;
import com.ruoyi.system.mapper.SysUserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 客服状态管理Service实现
 *
 * Redis 存储结构：
 *   cs:status:online             → Set<Long>   在线客服ID集合
 *   cs:status:busy               → Set<Long>   忙碌客服ID集合
 *   cs:agent:{userId}:status     → String       单个客服当前状态（0/1/2/3）
 *   cs:agent:{userId}:sessions   → Set<Long>   客服当前进行中的会话ID集合
 *   cs:config:maxConcurrent      → String       最大并发接待数（默认10）
 */
@Service
public class CsAgentStatusServiceImpl implements ICsAgentStatusService {

    private static final Logger log = LoggerFactory.getLogger(CsAgentStatusServiceImpl.class);

    /** 状态常量 */
    public static final String STATUS_ONLINE  = "0";
    public static final String STATUS_BUSY    = "1";
    public static final String STATUS_OFFLINE = "2";
    public static final String STATUS_AWAY    = "3";

    /** Redis Key 前缀 */
    private static final String KEY_ONLINE         = "cs:status:online";
    private static final String KEY_BUSY           = "cs:status:busy";
    private static final String KEY_AGENT_STATUS   = "cs:agent:%d:status";
    private static final String KEY_AGENT_SESSIONS = "cs:agent:%d:sessions";
    private static final String KEY_MAX_CONCURRENT = "cs:config:maxConcurrent";

    /** 默认最大并发接待数 */
    private static final int DEFAULT_MAX_CONCURRENT = 10;

    @Autowired
    private RedisCache redisCache;

    @Autowired(required = false)
    private SysUserMapper sysUserMapper;

    // ======================== 状态查询 ========================

    @Override
    public String getAgentStatus(Long userId) {
        String status = redisCache.getCacheObject(String.format(KEY_AGENT_STATUS, userId));
        return status != null ? status : STATUS_OFFLINE;
    }

    @Override
    public void updateAgentStatus(Long userId, String status) {
        // 1. 从所有状态集合中移除
        removeFromAllStatusSets(userId);

        // 2. 加入新的状态集合
        if (STATUS_ONLINE.equals(status)) {
            redisCache.setCacheSet(KEY_ONLINE, Collections.singleton(userId));
        } else if (STATUS_BUSY.equals(status)) {
            redisCache.setCacheSet(KEY_BUSY, Collections.singleton(userId));
        }
        // 离线和离开状态不加入任何集合（不参与分配）

        // 3. 记录个人状态
        redisCache.setCacheObject(String.format(KEY_AGENT_STATUS, userId), status);

        log.info("客服[{}]状态变更为: {}", userId, getStatusName(status));
    }

    // ======================== 上下线 ========================

    @Override
    public void agentOnline(Long userId) {
        updateAgentStatus(userId, STATUS_ONLINE);
        log.info("客服[{}]上线", userId);
    }

    @Override
    public void agentOffline(Long userId) {
        updateAgentStatus(userId, STATUS_OFFLINE);
        // 清空该客服的活跃会话记录（会话本身不关闭，仅清理Redis记录）
        redisCache.deleteObject(String.format(KEY_AGENT_SESSIONS, userId));
        log.info("客服[{}]下线", userId);
    }

    // ======================== 状态集合查询 ========================

    @Override
    public Set<Long> getOnlineAgents() {
        Set<Long> agents = redisCache.getCacheSet(KEY_ONLINE);
        return agents != null ? agents : Collections.emptySet();
    }

    @Override
    public Set<Long> getBusyAgents() {
        Set<Long> agents = redisCache.getCacheSet(KEY_BUSY);
        return agents != null ? agents : Collections.emptySet();
    }

    // ======================== 会话数管理 ========================

    @Override
    public int getActiveSessionCount(Long userId) {
        Set<Long> sessions = redisCache.getCacheSet(String.format(KEY_AGENT_SESSIONS, userId));
        return sessions != null ? sessions.size() : 0;
    }

    @Override
    public void addActiveSession(Long userId, Long sessionId) {
        String key = String.format(KEY_AGENT_SESSIONS, userId);
        redisCache.setCacheSet(key, Collections.singleton(sessionId));
        log.info("客服[{}]接入会话[{}]，当前会话数: {}", userId, sessionId, getActiveSessionCount(userId));

        // 自动判断是否需要切换状态
        autoSwitchStatus(userId);
    }

    @Override
    public void removeActiveSession(Long userId, Long sessionId) {
        String key = String.format(KEY_AGENT_SESSIONS, userId);
        Set<Long> sessions = redisCache.getCacheSet(key);
        if (sessions != null) {
            sessions.remove(sessionId);
            // 重新写回（如果为空则删除key）
            if (sessions.isEmpty()) {
                redisCache.deleteObject(key);
            } else {
                redisCache.deleteObject(key);
                redisCache.setCacheSet(key, sessions);
            }
        }
        log.info("客服[{}]结束会话[{}]，当前会话数: {}", userId, sessionId, getActiveSessionCount(userId));

        // 自动判断是否需要恢复在线
        autoSwitchStatus(userId);
    }

    // ======================== 自动状态切换 ========================

    @Override
    public void autoSwitchStatus(Long userId) {
        String currentStatus = getAgentStatus(userId);

        // 只有在线或忙碌状态才自动切换（离线和离开不自动切换）
        if (!STATUS_ONLINE.equals(currentStatus) && !STATUS_BUSY.equals(currentStatus)) {
            return;
        }

        int activeCount = getActiveSessionCount(userId);
        int maxConcurrent = getMaxConcurrent();

        if (activeCount >= maxConcurrent && STATUS_ONLINE.equals(currentStatus)) {
            // 会话数达到上限，自动切为忙碌
            updateAgentStatus(userId, STATUS_BUSY);
            log.info("客服[{}]会话数({})达到上限({})，自动切为忙碌", userId, activeCount, maxConcurrent);
        } else if (activeCount < maxConcurrent && STATUS_BUSY.equals(currentStatus)) {
            // 会话数降至阈值以下，自动恢复在线
            updateAgentStatus(userId, STATUS_ONLINE);
            log.info("客服[{}]会话数({})降至阈值以下，自动恢复在线", userId, activeCount);
        }
    }

    // ======================== 管理查询 ========================

    @Override
    public List<Map<String, Object>> getAllAgentStatusList() {
        // 合并在线和忙碌的客服
        Set<Long> allAgents = new HashSet<>();
        allAgents.addAll(getOnlineAgents());
        allAgents.addAll(getBusyAgents());

        List<Map<String, Object>> result = new ArrayList<>();
        for (Long userId : allAgents) {
            Map<String, Object> info = new HashMap<>();
            info.put("userId", userId);
            info.put("status", getAgentStatus(userId));
            info.put("statusName", getStatusName(getAgentStatus(userId)));
            info.put("activeSessionCount", getActiveSessionCount(userId));
            // 如果有 sysUserMapper，可以查询用户名
            if (sysUserMapper != null) {
                try {
                    var user = sysUserMapper.selectUserById(userId);
                    if (user != null) {
                        info.put("userName", user.getNickName());
                    }
                } catch (Exception e) {
                    info.put("userName", "未知");
                }
            }
            result.add(info);
        }
        return result;
    }

    // ======================== 配置管理 ========================

    @Override
    public int getMaxConcurrent() {
        Integer val = redisCache.getCacheObject(KEY_MAX_CONCURRENT);
        return val != null ? val : DEFAULT_MAX_CONCURRENT;
    }

    @Override
    public void setMaxConcurrent(int maxConcurrent) {
        redisCache.setCacheObject(KEY_MAX_CONCURRENT, maxConcurrent);
    }

    // ======================== 私有方法 ========================

    /**
     * 从所有状态集合中移除指定客服
     */
    private void removeFromAllStatusSets(Long userId) {
        removeFromSet(KEY_ONLINE, userId);
        removeFromSet(KEY_BUSY, userId);
    }

    /**
     * 从指定 Set 中移除元素
     */
    private void removeFromSet(String key, Long userId) {
        Set<Long> set = redisCache.getCacheSet(key);
        if (set != null && set.remove(userId)) {
            redisCache.deleteObject(key);
            if (!set.isEmpty()) {
                redisCache.setCacheSet(key, set);
            }
        }
    }

    /**
     * 获取状态名称
     */
    private String getStatusName(String status) {
        switch (status) {
            case STATUS_ONLINE:  return "在线";
            case STATUS_BUSY:    return "忙碌";
            case STATUS_OFFLINE: return "离线";
            case STATUS_AWAY:    return "离开";
            default: return "未知";
        }
    }
}
