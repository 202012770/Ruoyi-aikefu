package com.ruoyi.kefu.assignment;

public enum AssignmentStrategy {
    MANUAL("MANUAL", "手动接入"),
    ROUND_ROBIN("ROUND_ROBIN", "轮询分配"),
    LEAST_LOADED("LEAST_LOADED", "最少会话优先"),
    RANDOM("RANDOM", "随机分配");

    private final String code;
    private final String label;
    AssignmentStrategy(String code, String label) { this.code = code; this.label = label; }
    public String getCode() { return code; }
    public String getLabel() { return label; }
    public static AssignmentStrategy fromCode(String code) {
        for (AssignmentStrategy s : values()) if (s.code.equals(code)) return s;
        return MANUAL;
    }
}
