package com.ruoyi.kefu.service.impl;

import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.kefu.domain.CsSession;
import com.ruoyi.kefu.mapper.CsSessionMapper;
import com.ruoyi.kefu.service.ICsSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * 客服会话Service业务层处理
 */
@Service
public class CsSessionServiceImpl implements ICsSessionService {

    @Autowired
    private CsSessionMapper csSessionMapper;

    @Override
    public CsSession selectCsSessionById(Long sessionId) {
        return csSessionMapper.selectCsSessionById(sessionId);
    }

    @Override
    public CsSession selectCsSessionByNo(String sessionNo) {
        return csSessionMapper.selectCsSessionByNo(sessionNo);
    }

    @Override
    public List<CsSession> selectCsSessionList(CsSession csSession) {
        return csSessionMapper.selectCsSessionList(csSession);
    }

    @Override
    public List<CsSession> selectWaitingSessionList() {
        return csSessionMapper.selectWaitingSessionList();
    }

    @Override
    public List<CsSession> selectActiveSessionsByCsUserId(Long csUserId) {
        return csSessionMapper.selectActiveSessionsByCsUserId(csUserId);
    }

    @Override
    public CsSession createSession(Long userId, String userName) {
        CsSession session = new CsSession();
        session.setSessionNo(generateSessionNo());
        session.setUserId(userId);
        session.setUserName(userName);
        session.setStatus("0"); // 等待中
        csSessionMapper.insertCsSession(session);
        return session;
    }

    @Override
    public int acceptSession(Long sessionId, Long csUserId, String csUserName) {
        CsSession session = new CsSession();
        session.setSessionId(sessionId);
        session.setCsUserId(csUserId);
        session.setCsUserName(csUserName);
        session.setStatus("1"); // 进行中
        session.setStartTime(new Date());
        return csSessionMapper.updateCsSession(session);
    }

    @Override
    public int closeSession(Long sessionId) {
        CsSession session = new CsSession();
        session.setSessionId(sessionId);
        session.setStatus("2"); // 已结束
        session.setEndTime(new Date());
        return csSessionMapper.updateCsSession(session);
    }

    @Override
    public int rateSession(Long sessionId, Integer rating, String ratingContent) {
        CsSession session = new CsSession();
        session.setSessionId(sessionId);
        session.setRating(rating);
        session.setRatingContent(ratingContent);
        return csSessionMapper.updateCsSession(session);
    }

    @Override
    public int insertCsSession(CsSession csSession) {
        return csSessionMapper.insertCsSession(csSession);
    }

    @Override
    public int updateCsSession(CsSession csSession) {
        return csSessionMapper.updateCsSession(csSession);
    }

    @Override
    public int deleteCsSessionById(Long sessionId) {
        return csSessionMapper.deleteCsSessionById(sessionId);
    }

    @Override
    public int countWaitingSessions() {
        return csSessionMapper.countWaitingSessions();
    }

    @Override
    public int countTodaySessions() {
        return csSessionMapper.countTodaySessions();
    }

    /**
     * 生成会话编号
     */
    private String generateSessionNo() {
        return "CS" + DateUtils.dateTimeNow() + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }
}
