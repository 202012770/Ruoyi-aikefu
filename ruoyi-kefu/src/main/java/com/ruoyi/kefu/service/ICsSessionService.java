package com.ruoyi.kefu.service;

import com.ruoyi.kefu.domain.CsSession;
import java.util.List;

/**
 * 客服会话Service接口
 */
public interface ICsSessionService {

    public CsSession selectCsSessionById(Long sessionId);

    public CsSession selectCsSessionByNo(String sessionNo);

    public List<CsSession> selectCsSessionList(CsSession csSession);

    public List<CsSession> selectWaitingSessionList();

    public List<CsSession> selectActiveSessionsByCsUserId(Long csUserId);

    /**
     * 创建新会话（访客发起）
     */
    public CsSession createSession(Long userId, String userName);

    /**
     * 客服接入会话
     */
    public int acceptSession(Long sessionId, Long csUserId, String csUserName);

    /**
     * 关闭会话
     */
    public int closeSession(Long sessionId);

    /**
     * 会话评价
     */
    public int rateSession(Long sessionId, Integer rating, String ratingContent);

    public int insertCsSession(CsSession csSession);

    public int updateCsSession(CsSession csSession);

    public int deleteCsSessionById(Long sessionId);

    public int countWaitingSessions();

    public int countTodaySessions();
}
