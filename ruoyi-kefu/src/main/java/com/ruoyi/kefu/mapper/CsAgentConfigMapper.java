package com.ruoyi.kefu.mapper;
import com.ruoyi.kefu.domain.CsAgentConfig;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
@Mapper
public interface CsAgentConfigMapper {
    CsAgentConfig selectCsAgentConfigById(Long agentId);
    List<CsAgentConfig> selectCsAgentConfigList(CsAgentConfig config);
    int insertCsAgentConfig(CsAgentConfig config);
    int updateCsAgentConfig(CsAgentConfig config);
    int deleteCsAgentConfigById(Long agentId);
}
