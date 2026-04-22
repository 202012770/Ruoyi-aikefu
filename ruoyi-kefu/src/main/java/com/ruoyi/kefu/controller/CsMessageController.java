package com.ruoyi.kefu.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.kefu.domain.CsMessage;
import com.ruoyi.kefu.service.ICsMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 消息记录Controller
 */
@RestController
@RequestMapping("/customer/message")
public class CsMessageController extends BaseController {

    @Autowired
    private ICsMessageService csMessageService;

    /**
     * 查询消息记录列表
     */
    @PreAuthorize("@ss.hasPermi('customer:message:list')")
    @GetMapping("/list")
    public TableDataInfo list(CsMessage csMessage) {
        startPage();
        List<CsMessage> list = csMessageService.selectCsMessageList(csMessage);
        return getDataTable(list);
    }
}
