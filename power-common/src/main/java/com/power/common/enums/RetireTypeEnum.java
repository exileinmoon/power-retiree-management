package com.power.common.enums;

/**
 * 退休类型枚举（档案业务核心字段）。
 */
public enum RetireTypeEnum {
    NORMAL(1, "正常退休"),
    ILLNESS(2, "病退"),
    INTERNAL(3, "内退"),
    RESIGN(4, "退职");

    private final int code;
    private final String desc;

    RetireTypeEnum(int code, String desc) {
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

