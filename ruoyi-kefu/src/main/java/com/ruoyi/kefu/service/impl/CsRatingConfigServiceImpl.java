package com.ruoyi.kefu.service.impl;
import com.ruoyi.kefu.domain.CsRatingConfig;
import com.ruoyi.kefu.mapper.CsRatingConfigMapper;
import com.ruoyi.kefu.service.ICsRatingConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class CsRatingConfigServiceImpl implements ICsRatingConfigService {
    @Autowired private CsRatingConfigMapper mapper;
    @Override public List<CsRatingConfig> selectConfigList(CsRatingConfig c) { return mapper.selectConfigList(c); }
    @Override public String getConfigValue(String key) { CsRatingConfig c = mapper.selectConfigByKey(key); return c != null ? c.getConfigValue() : null; }
    @Override public int updateConfig(CsRatingConfig c) { return mapper.updateConfig(c); }
}
