package com.power.common.enums;

/**
 * 电力行业离退休业务常见岗位类型（用于档案与待遇核算规则关联）。
 */
public enum PostTypeEnum {
    MANAGEMENT(1, "管理"),
    OPERATION(2, "生产运行"),
    MAINTENANCE(3, "检修"),
    MARKETING(4, "营销"),
    DISPATCH(5, "调度"),
    OTHER(6, "其他");

    private final int code;
    private final String desc;

    PostTypeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}

