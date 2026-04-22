package com.ruoyi.kefu.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.kefu.domain.CsRatingConfig;
import com.ruoyi.kefu.service.ICsRatingConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/customer/rating")
public class CsRatingController extends BaseController {
    @Autowired private ICsRatingConfigService ratingConfigService;

    @PreAuthorize("@ss.hasPermi('customer:rating:list')")
    @GetMapping("/config/list")
    public AjaxResult listConfig() { return success(ratingConfigService.selectConfigList(new CsRatingConfig())); }

    @PreAuthorize("@ss.hasPermi('customer:rating:edit')")
    @Log(title = "评价配置", businessType = BusinessType.UPDATE)
    @PutMapping("/config")
    public AjaxResult updateConfig(@RequestBody CsRatingConfig config) { return toAjax(ratingConfigService.updateConfig(config)); }

    @PreAuthorize("@ss.hasPermi('customer:rating:edit')")
    @PutMapping("/config/batch")
    public AjaxResult batchUpdate(@RequestBody List<CsRatingConfig> configs) {
        int c = 0; for (CsRatingConfig cfg : configs) c += ratingConfigService.updateConfig(cfg);
        return toAjax(c);
    }
}
