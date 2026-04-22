package com.ruoyi.kefu.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.kefu.mapper.CsReportMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 报表统计Controller
 */
@RestController
@RequestMapping("/customer/report")
public class CsReportController extends BaseController {

    @Autowired
    private CsReportMapper reportMapper;

    @PreAuthorize("@ss.hasPermi('customer:report:view')")
    @GetMapping("/overview")
    public AjaxResult overview(@RequestParam(required = false) String beginTime,
                               @RequestParam(required = false) String endTime) {
        return success(reportMapper.selectOverviewStats(beginTime, endTime));
    }

    @PreAuthorize("@ss.hasPermi('customer:report:view')")
    @GetMapping("/sessionTrend")
    public AjaxResult sessionTrend(@RequestParam(required = false) String beginTime,
                                    @RequestParam(required = false) String endTime) {
        return success(reportMapper.selectDailySessionTrend(beginTime, endTime));
    }

    @PreAuthorize("@ss.hasPermi('customer:report:view')")
    @GetMapping("/messageTrend")
    public AjaxResult messageTrend(@RequestParam(required = false) String beginTime,
                                    @RequestParam(required = false) String endTime) {
        return success(reportMapper.selectDailyMessageTrend(beginTime, endTime));
    }

    @PreAuthorize("@ss.hasPermi('customer:report:view')")
    @GetMapping("/sourceStats")
    public AjaxResult sourceStats(@RequestParam(required = false) String beginTime,
                                   @RequestParam(required = false) String endTime) {
        return success(reportMapper.selectSourceStats(beginTime, endTime));
    }

    @PreAuthorize("@ss.hasPermi('customer:report:view')")
    @GetMapping("/agentWorkload")
    public AjaxResult agentWorkload(@RequestParam(required = false) String beginTime,
                                     @RequestParam(required = false) String endTime) {
        return success(reportMapper.selectAgentWorkload(beginTime, endTime));
    }

    @PreAuthorize("@ss.hasPermi('customer:report:view')")
    @GetMapping("/agentSatisfaction")
    public AjaxResult agentSatisfaction(@RequestParam(required = false) String beginTime,
                                         @RequestParam(required = false) String endTime) {
        return success(reportMapper.selectAgentSatisfaction(beginTime, endTime));
    }

    @PreAuthorize("@ss.hasPermi('customer:report:view')")
    @GetMapping("/firstContactRate")
    public AjaxResult firstContactRate(@RequestParam(required = false) String beginTime,
                                        @RequestParam(required = false) String endTime) {
        return success(reportMapper.selectFirstContactRate(beginTime, endTime));
    }
}
