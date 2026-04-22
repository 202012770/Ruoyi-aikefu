package com.ruoyi.kefu.mapper;

import com.ruoyi.kefu.domain.CsSession;
import java.util.List;

/**
 * 客服会话Mapper接口
 */
public interface CsSessionMapper {

    /**
     * 查询会话
     */
    public CsSession selectCsSessionById(Long sessionId);

    /**
     * 根据会话编号查询
     */
    public CsSession selectCsSessionByNo(String sessionNo);

    /**
     * 查询会话列表
     */
    public List<CsSession> selectCsSessionList(CsSession csSession);

    /**
     * 查询等待中的会话列表
     */
    public List<CsSession> selectWaitingSessionList();

    /**
     * 查询某客服的进行中会话
     */
    public List<CsSession> selectActiveSessionsByCsUserId(Long csUserId);

    /**
     * 新增会话
     */
    public int insertCsSession(CsSession csSession);

    /**
     * 修改会话
     */
    public int updateCsSession(CsSession csSession);

    /**
     * 删除会话
     */
    public int deleteCsSessionById(Long sessionId);

    /**
     * 统计等待中会话数
     */
    public int countWaitingSessions();

    /**
     * 统计今日会话数
     */
    public int countTodaySessions();
}
