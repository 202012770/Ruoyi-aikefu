package com.ruoyi.kefu.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.kefu.assignment.AssignmentEngine;
import com.ruoyi.kefu.assignment.AssignmentStrategy;
import com.ruoyi.kefu.domain.CsAgentConfig;
import com.ruoyi.kefu.domain.CsAssignmentConfig;
import com.ruoyi.kefu.service.ICsAgentConfigService;
import com.ruoyi.kefu.service.ICsAssignmentConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/customer/assignment")
public class CsAssignmentController extends BaseController {
    @Autowired private ICsAssignmentConfigService configService;
    @Autowired private ICsAgentConfigService agentConfigService;
    @Autowired private AssignmentEngine engine;

    @PreAuthorize("@ss.hasPermi('customer:assignment:list')")
    @GetMapping("/config/list")
    public AjaxResult listConfig() { return success(configService.selectConfigList(new CsAssignmentConfig())); }

    @PreAuthorize("@ss.hasPermi('customer:assignment:list')")
    @GetMapping("/strategies")
    public AjaxResult listStrategies() {
        List<Map<String, String>> list = new ArrayList<>();
        for (AssignmentStrategy s : AssignmentStrategy.values()) { Map<String, String> m = new HashMap<>(); m.put("code", s.getCode()); m.put("label", s.getLabel()); list.add(m); }
        return success(list);
    }

    @PreAuthorize("@ss.hasPermi('customer:assignment:list')")
    @GetMapping("/currentStrategy")
    public AjaxResult getCurrentStrategy() {
        AssignmentStrategy s = AssignmentStrategy.fromCode(engine.getAssignmentStrategyCode());
        Map<String, String> r = new HashMap<>(); r.put("code", s.getCode()); r.put("label", s.getLabel());
        return success(r);
    }

    @PreAuthorize("@ss.hasPermi('customer:assignment:edit')")
    @Log(title = "分配策略配置", businessType = BusinessType.UPDATE)
    @PutMapping("/config")
    public AjaxResult updateConfig(@RequestBody CsAssignmentConfig config) { return toAjax(configService.updateConfig(config)); }

    @PreAuthorize("@ss.hasPermi('customer:assignment:edit')")
    @PutMapping("/config/batch")
    public AjaxResult batchUpdate(@RequestBody List<CsAssignmentConfig> configs) { int c = 0; for (CsAssignmentConfig cfg : configs) c += configService.updateConfig(cfg); return toAjax(c); }

    @PreAuthorize("@ss.hasPermi('customer:assignment:agent')")
    @GetMapping("/agent/list")
    public TableDataInfo listAgent(CsAgentConfig config) { startPage(); return getDataTable(agentConfigService.selectCsAgentConfigList(config)); }

    @PreAuthorize("@ss.hasPermi('customer:assignment:agent')")
    @GetMapping("/agent/{agentId}")
    public AjaxResult getAgent(@PathVariable Long agentId) { return success(agentConfigService.selectCsAgentConfigById(agentId)); }

    @PreAuthorize("@ss.hasPermi('customer:assignment:agent')")
    @PostMapping("/agent")
    public AjaxResult addAgent(@RequestBody CsAgentConfig config) { return toAjax(agentConfigService.insertCsAgentConfig(config)); }

    @PreAuthorize("@ss.hasPermi('customer:assignment:agent')")
    @PutMapping("/agent")
    public AjaxResult editAgent(@RequestBody CsAgentConfig config) { return toAjax(agentConfigService.updateCsAgentConfig(config)); }

    @PreAuthorize("@ss.hasPermi('customer:assignment:agent')")
    @DeleteMapping("/agent/{agentId}")
    public AjaxResult removeAgent(@PathVariable Long agentId) { return toAjax(agentConfigService.deleteCsAgentConfigById(agentId)); }

    @PreAuthorize("@ss.hasPermi('customer:assignment:list')")
    @GetMapping("/runtime")
    public AjaxResult getRuntime() {
        Map<String, Object> info = new HashMap<>();
        info.put("onlineAgentCount", engine.getOnlineAgentCount());
        info.put("strategy", engine.getAssignmentStrategyCode());
        info.put("maxSessionsPerAgent", engine.getMaxSessionsPerAgent());
        info.put("maxQueueSize", engine.getMaxQueueSize());
        Map<Long, Integer> loads = new HashMap<>();
        for (Long id : engine.getOnlineAgentIds()) loads.put(id, engine.getAgentLoad(id));
        info.put("agentLoads", loads);
        return success(info);
    }
}
