package com.ruoyi.kefu.service;
import com.ruoyi.kefu.domain.CsAgentConfig;
import java.util.List;
public interface ICsAgentConfigService {
    CsAgentConfig selectCsAgentConfigById(Long agentId);
    List<CsAgentConfig> selectCsAgentConfigList(CsAgentConfig config);
    int insertCsAgentConfig(CsAgentConfig config);
    int updateCsAgentConfig(CsAgentConfig config);
    int deleteCsAgentConfigById(Long agentId);
}
