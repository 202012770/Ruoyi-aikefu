package com.ruoyi.kefu.service.impl;
import com.ruoyi.kefu.domain.CsAssignmentConfig;
import com.ruoyi.kefu.mapper.CsAssignmentConfigMapper;
import com.ruoyi.kefu.service.ICsAssignmentConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class CsAssignmentConfigServiceImpl implements ICsAssignmentConfigService {
    @Autowired
    private CsAssignmentConfigMapper configMapper;
    @Override
    public List<CsAssignmentConfig> selectConfigList(CsAssignmentConfig config) { return configMapper.selectConfigList(config); }
    @Override
    public String getConfigValue(String configKey) {
        CsAssignmentConfig c = configMapper.selectConfigByKey(configKey);
        return c != null ? c.getConfigValue() : null;
    }
    @Override
    public int updateConfig(CsAssignmentConfig config) { return configMapper.updateConfig(config); }
}
