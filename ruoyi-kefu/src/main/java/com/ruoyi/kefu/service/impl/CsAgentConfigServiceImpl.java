package com.ruoyi.kefu.service.impl;
import com.ruoyi.kefu.domain.CsAgentConfig;
import com.ruoyi.kefu.mapper.CsAgentConfigMapper;
import com.ruoyi.kefu.service.ICsAgentConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class CsAgentConfigServiceImpl implements ICsAgentConfigService {
    @Autowired private CsAgentConfigMapper mapper;
    @Override public CsAgentConfig selectCsAgentConfigById(Long agentId) { return mapper.selectCsAgentConfigById(agentId); }
    @Override public List<CsAgentConfig> selectCsAgentConfigList(CsAgentConfig c) { return mapper.selectCsAgentConfigList(c); }
    @Override public int insertCsAgentConfig(CsAgentConfig c) { return mapper.insertCsAgentConfig(c); }
    @Override public int updateCsAgentConfig(CsAgentConfig c) { return mapper.updateCsAgentConfig(c); }
    @Override public int deleteCsAgentConfigById(Long agentId) { return mapper.deleteCsAgentConfigById(agentId); }
}
