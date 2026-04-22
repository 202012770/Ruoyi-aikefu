package com.ruoyi.kefu.domain;
import com.ruoyi.common.core.domain.BaseEntity;
public class CsAgentConfig extends BaseEntity {
    private static final long serialVersionUID = 1L;
    private Long agentId;
    private Integer maxSessions;
    private Integer priorityLevel;
    private String skillGroups;
    private String status;
    private String agentName;
    public Long getAgentId() { return agentId; }
    public void setAgentId(Long agentId) { this.agentId = agentId; }
    public Integer getMaxSessions() { return maxSessions; }
    public void setMaxSessions(Integer maxSessions) { this.maxSessions = maxSessions; }
    public Integer getPriorityLevel() { return priorityLevel; }
    public void setPriorityLevel(Integer priorityLevel) { this.priorityLevel = priorityLevel; }
    public String getSkillGroups() { return skillGroups; }
    public void setSkillGroups(String skillGroups) { this.skillGroups = skillGroups; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getAgentName() { return agentName; }
    public void setAgentName(String agentName) { this.agentName = agentName; }
}
