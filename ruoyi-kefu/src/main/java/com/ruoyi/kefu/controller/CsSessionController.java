package com.ruoyi.kefu.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.kefu.domain.CsSession;
import com.ruoyi.kefu.service.ICsSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 客服会话Controller
 */
@RestController
@RequestMapping("/customer/session")
public class CsSessionController extends BaseController {

    @Autowired
    private ICsSessionService csSessionService;

    /**
     * 查询会话列表
     */
    @PreAuthorize("@ss.hasPermi('customer:session:list')")
    @GetMapping("/list")
    public TableDataInfo list(CsSession csSession) {
        startPage();
        List<CsSession> list = csSessionService.selectCsSessionList(csSession);
        return getDataTable(list);
    }

    /**
     * 获取会话详细信息
     */
    @PreAuthorize("@ss.hasPermi('customer:session:list')")
    @GetMapping("/{sessionId}")
    public AjaxResult getInfo(@PathVariable("sessionId") Long sessionId) {
        return success(csSessionService.selectCsSessionById(sessionId));
    }

    /**
     * 关闭会话
     */
    @PreAuthorize("@ss.hasPermi('customer:session:close')")
    @Log(title = "客服会话", businessType = BusinessType.UPDATE)
    @PutMapping("/close/{sessionId}")
    public AjaxResult close(@PathVariable("sessionId") Long sessionId) {
        return toAjax(csSessionService.closeSession(sessionId));
    }

    /**
     * 删除会话
     */
    @PreAuthorize("@ss.hasPermi('customer:session:remove')")
    @Log(title = "客服会话", businessType = BusinessType.DELETE)
    @DeleteMapping("/{sessionIds}")
    public AjaxResult remove(@PathVariable Long[] sessionIds) {
        int count = 0;
        for (Long sessionId : sessionIds) {
            count += csSessionService.deleteCsSessionById(sessionId);
        }
        return toAjax(count);
    }

    /**
     * 获取等待中会话数量
     */
    @GetMapping("/waitingCount")
    public AjaxResult waitingCount() {
        return success(csSessionService.countWaitingSessions());
    }
}
