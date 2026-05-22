package com.power.common.enums;

/**
 * 通用状态枚举。
 */
public enum CommonStatusEnum {
    DISABLED(0, "停用"),
    ENABLED(1, "启用");

    private final int code;
    private final String desc;

    CommonStatusEnum(int code, String desc) {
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

