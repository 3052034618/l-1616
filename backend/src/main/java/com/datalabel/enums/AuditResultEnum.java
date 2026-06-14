package com.datalabel.enums;

import lombok.Getter;

@Getter
public enum AuditResultEnum {

    PASSED(1, "通过"),
    REJECTED(2, "拒绝"),
    NEED_REVIEW(3, "需复核");

    private final Integer code;
    private final String desc;

    AuditResultEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static AuditResultEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (AuditResultEnum result : values()) {
            if (result.getCode().equals(code)) {
                return result;
            }
        }
        return null;
    }
}
