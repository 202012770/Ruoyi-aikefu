package com.ruoyi.kefu.mapper;
import com.ruoyi.kefu.domain.CsAssignmentConfig;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
@Mapper
public interface CsAssignmentConfigMapper {
    List<CsAssignmentConfig> selectConfigList(CsAssignmentConfig config);
    CsAssignmentConfig selectConfigByKey(String configKey);
    int updateConfig(CsAssignmentConfig config);
    int insertConfig(CsAssignmentConfig config);
}
