package com.ruoyi.kefu.service;
import com.ruoyi.kefu.domain.CsAssignmentConfig;
import java.util.List;
public interface ICsAssignmentConfigService {
    List<CsAssignmentConfig> selectConfigList(CsAssignmentConfig config);
    String getConfigValue(String configKey);
    int updateConfig(CsAssignmentConfig config);
}
