package com.ruoyi.kefu.mapper;

import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 报表统计 Mapper
 */
public interface CsReportMapper {
    /** 报表总览数据 */
    Map<String, Object> selectOverviewStats(@Param("beginTime") String beginTime, @Param("endTime") String endTime);

    /** 按日统计会话量趋势 */
    List<Map<String, Object>> selectDailySessionTrend(@Param("beginTime") String beginTime, @Param("endTime") String endTime);

    /** 按日统计消息量趋势 */
    List<Map<String, Object>> selectDailyMessageTrend(@Param("beginTime") String beginTime, @Param("endTime") String endTime);

    /** 聊天入口来源统计 */
    List<Map<String, Object>> selectSourceStats(@Param("beginTime") String beginTime, @Param("endTime") String endTime);

    /** 客服工作量统计 */
    List<Map<String, Object>> selectAgentWorkload(@Param("beginTime") String beginTime, @Param("endTime") String endTime);

    /** 客服满意度统计 */
    List<Map<String, Object>> selectAgentSatisfaction(@Param("beginTime") String beginTime, @Param("endTime") String endTime);

    /** 一次性解决率（只有一轮会话的访客占比） */
    Map<String, Object> selectFirstContactRate(@Param("beginTime") String beginTime, @Param("endTime") String endTime);
}
