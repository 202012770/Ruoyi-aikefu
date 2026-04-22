package com.ruoyi.kefu.service;

import java.util.Map;
import java.util.Set;

/**
 * 客服状态管理Service接口
 *
 * 客服状态值：
 *   0 = 在线（可接待，优先分配）
 *   1 = 忙碌（可接待，低优先级）
 *   2 = 离线（不可接待）
 *   3 = 离开（不可接待）
 */
public interface ICsAgentStatusService {

    /**
     * 获取客服当前状态
     *
     * @param userId 客服用户ID
     * @return 状态值（0/1/2/3），未设置时返回 "2"（离线）
     */
    String getAgentStatus(Long userId);

    /**
     * 更新客服状态
     * 会同时维护 Redis 中的状态集合（online/busy）
     *
     * @param userId 客服用户ID
     * @param status 目标状态（0/1/2/3）
     */
    void updateAgentStatus(Long userId, String status);

    /**
     * 客服上线（登录时调用）
     * 将状态设为在线，并触发等待队列处理
     *
     * @param userId 客服用户ID
     */
    void agentOnline(Long userId);

    /**
     * 客服下线（退出登录或WebSocket断连时调用）
     * 将状态设为离线
     *
     * @param userId 客服用户ID
     */
    void agentOffline(Long userId);

    /**
     * 获取所有在线状态的客服ID集合
     *
     * @return 在线客服ID集合
     */
    Set<Long> getOnlineAgents();

    /**
     * 获取所有忙碌状态的客服ID集合
     *
     * @return 忙碌客服ID集合
     */
    Set<Long> getBusyAgents();

    /**
     * 获取客服当前进行中的会话数
     *
     * @param userId 客服用户ID
     * @return 进行中会话数
     */
    int getActiveSessionCount(Long userId);

    /**
     * 记录客服接入一个新会话（进行中会话数+1）
     *
     * @param userId    客服用户ID
     * @param sessionId 会话ID
     */
    void addActiveSession(Long userId, Long sessionId);

    /**
     * 记录客服结束一个会话（进行中会话数-1）
     * 如果会话数降至阈值以下，自动恢复在线状态
     *
     * @param userId    客服用户ID
     * @param sessionId 会话ID
     */
    void removeActiveSession(Long userId, Long sessionId);

    /**
     * 根据当前会话数自动判断并切换客服状态
     * - 会话数 >= maxConcurrent → 自动切为忙碌
     * - 会话数 < maxConcurrent 且当前为忙碌 → 自动恢复在线
     *
     * @param userId 客服用户ID
     */
    void autoSwitchStatus(Long userId);

    /**
     * 获取所有客服的状态信息（用于管理页面展示）
     *
     * @return 客服状态列表，每项包含 userId, userName, status, activeSessionCount
     */
    java.util.List<Map<String, Object>> getAllAgentStatusList();

    /**
     * 获取最大并发接待数配置
     *
     * @return 最大并发接待数，默认10
     */
    int getMaxConcurrent();

    /**
     * 设置最大并发接待数配置
     *
     * @param maxConcurrent 最大并发数
     */
    void setMaxConcurrent(int maxConcurrent);
}
