package com.ruoyi.kefu.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.kefu.service.ICsAgentStatusService;
import com.ruoyi.kefu.service.ICsSessionAssignService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 客服状态管理Controller
 *
 * 状态值说明：
 *   0 = 在线（可接待，优先分配）
 *   1 = 忙碌（可接待，低优先级）
 *   2 = 离线（不可接待）
 *   3 = 离开（不可接待）
 */
@RestController
@RequestMapping("/customer/agent")
public class CsAgentController extends BaseController {

    @Autowired
    private ICsAgentStatusService agentStatusService;

    @Autowired
    private ICsSessionAssignService sessionAssignService;

    /**
     * 获取当前客服的状态
     */
    @GetMapping("/status")
    public AjaxResult getMyStatus() {
        Long userId = SecurityUtils.getUserId();
        String status = agentStatusService.getAgentStatus(userId);
        int activeCount = agentStatusService.getActiveSessionCount(userId);
        int maxConcurrent = agentStatusService.getMaxConcurrent();

        AjaxResult result = success();
        result.put("status", status);
        result.put("activeSessionCount", activeCount);
        result.put("maxConcurrent", maxConcurrent);
        return result;
    }

    /**
     * 切换客服状态
     *
     * @param status 目标状态（0=在线, 1=忙碌, 2=离线, 3=离开）
     */
    @Log(title = "客服状态", businessType = BusinessType.UPDATE)
    @PutMapping("/status/{status}")
    public AjaxResult changeStatus(@PathVariable("status") String status) {
        // 校验状态值
        if (!"0".equals(status) && !"1".equals(status) &&
            !"2".equals(status) && !"3".equals(status)) {
            return error("无效的状态值，有效值为 0/1/2/3");
        }

        Long userId = SecurityUtils.getUserId();
        agentStatusService.updateAgentStatus(userId, status);

        // 如果变为在线，触发等待队列检查
        if ("0".equals(status)) {
            sessionAssignService.processWaitingQueue();
        }

        return success("状态切换成功");
    }

    /**
     * 客服上线（前端登录后调用）
     */
    @PostMapping("/online")
    public AjaxResult online() {
        Long userId = SecurityUtils.getUserId();
        agentStatusService.agentOnline(userId);

        // 上线后自动处理等待队列
        sessionAssignService.processWaitingQueue();

        return success("已上线");
    }

    /**
     * 客服下线
     */
    @PostMapping("/offline")
    public AjaxResult offline() {
        Long userId = SecurityUtils.getUserId();
        agentStatusService.agentOffline(userId);
        return success("已下线");
    }

    /**
     * 获取所有客服状态列表（管理页面用）
     */
    @GetMapping("/statusList")
    public AjaxResult statusList() {
        return success(agentStatusService.getAllAgentStatusList());
    }

    /**
     * 获取最大并发接待数配置
     */
    @GetMapping("/maxConcurrent")
    public AjaxResult getMaxConcurrent() {
        return success(agentStatusService.getMaxConcurrent());
    }

    /**
     * 设置最大并发接待数配置
     */
    @Log(title = "客服配置", businessType = BusinessType.UPDATE)
    @PutMapping("/maxConcurrent/{value}")
    public AjaxResult setMaxConcurrent(@PathVariable("value") Integer value) {
        if (value == null || value < 1 || value > 100) {
            return error("最大并发数应在1-100之间");
        }
        agentStatusService.setMaxConcurrent(value);
        return success("配置已更新");
    }
}
