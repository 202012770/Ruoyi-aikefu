package com.ruoyi.kefu.domain;
import com.ruoyi.common.core.domain.BaseEntity;
public class CsAssignmentConfig extends BaseEntity {
    private static final long serialVersionUID = 1L;
    private Long configId;
    private String configKey;
    private String configValue;
    private String configDesc;
    public Long getConfigId() { return configId; }
    public void setConfigId(Long configId) { this.configId = configId; }
    public String getConfigKey() { return configKey; }
    public void setConfigKey(String configKey) { this.configKey = configKey; }
    public String getConfigValue() { return configValue; }
    public void setConfigValue(String configValue) { this.configValue = configValue; }
    public String getConfigDesc() { return configDesc; }
    public void setConfigDesc(String configDesc) { this.configDesc = configDesc; }
}
