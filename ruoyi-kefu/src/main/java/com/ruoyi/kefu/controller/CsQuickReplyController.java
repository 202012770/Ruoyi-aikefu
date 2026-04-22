package com.ruoyi.kefu.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.kefu.domain.CsQuickReply;
import com.ruoyi.kefu.service.ICsQuickReplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 快捷回复Controller
 */
@RestController
@RequestMapping("/customer/quickReply")
public class CsQuickReplyController extends BaseController {

    @Autowired
    private ICsQuickReplyService csQuickReplyService;

    /**
     * 查询快捷回复列表
     */
    @PreAuthorize("@ss.hasPermi('customer:quickReply:list')")
    @GetMapping("/list")
    public TableDataInfo list(CsQuickReply csQuickReply) {
        startPage();
        List<CsQuickReply> list = csQuickReplyService.selectCsQuickReplyList(csQuickReply);
        return getDataTable(list);
    }

    /**
     * 获取快捷回复详细信息
     */
    @PreAuthorize("@ss.hasPermi('customer:quickReply:list')")
    @GetMapping("/{replyId}")
    public AjaxResult getInfo(@PathVariable("replyId") Long replyId) {
        return success(csQuickReplyService.selectCsQuickReplyById(replyId));
    }

    /**
     * 新增快捷回复
     */
    @PreAuthorize("@ss.hasPermi('customer:quickReply:add')")
    @Log(title = "快捷回复", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CsQuickReply csQuickReply) {
        return toAjax(csQuickReplyService.insertCsQuickReply(csQuickReply));
    }

    /**
     * 修改快捷回复
     */
    @PreAuthorize("@ss.hasPermi('customer:quickReply:edit')")
    @Log(title = "快捷回复", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CsQuickReply csQuickReply) {
        return toAjax(csQuickReplyService.updateCsQuickReply(csQuickReply));
    }

    /**
     * 删除快捷回复
     */
    @PreAuthorize("@ss.hasPermi('customer:quickReply:remove')")
    @Log(title = "快捷回复", businessType = BusinessType.DELETE)
    @DeleteMapping("/{replyIds}")
    public AjaxResult remove(@PathVariable Long[] replyIds) {
        return toAjax(csQuickReplyService.deleteCsQuickReplyByIds(replyIds));
    }
}
