package com.ruoyi.kefu.service;

import com.ruoyi.kefu.domain.CsSession;

/**
 * 会话分配Service接口
 *
 * 分配策略：状态优先 + 负载均衡
 *   1. 优先从「在线」客服中选取当前会话数最少的
 *   2. 在线客服都满了，从「忙碌」客服中选取
 *   3. 无可用客服，返回null，会话进入等待队列
 */
public interface ICsSessionAssignService {

    /**
     * 为会话分配客服
     *
     * @param session 待分配的会话
     * @return 分配到的客服ID，null表示无可用客服
     */
    Long assignAgent(CsSession session);

    /**
     * 处理等待队列
     * 当有客服上线或状态恢复在线时调用，自动将等待中的会话分配给可用客服
     */
    void processWaitingQueue();
}
