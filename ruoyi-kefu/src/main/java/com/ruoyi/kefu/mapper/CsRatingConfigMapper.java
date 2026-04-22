package com.ruoyi.kefu.mapper;
import com.ruoyi.kefu.domain.CsRatingConfig;
import java.util.List;
public interface CsRatingConfigMapper {
    List<CsRatingConfig> selectConfigList(CsRatingConfig config);
    CsRatingConfig selectConfigByKey(String configKey);
    int updateConfig(CsRatingConfig config);
}
