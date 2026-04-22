package com.ruoyi.kefu.service;
import com.ruoyi.kefu.domain.CsRatingConfig;
import java.util.List;
public interface ICsRatingConfigService {
    List<CsRatingConfig> selectConfigList(CsRatingConfig config);
    String getConfigValue(String configKey);
    int updateConfig(CsRatingConfig config);
}
