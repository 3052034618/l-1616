package com.datalabel.enums;

import lombok.Getter;

@Getter
public enum RoleEnum {

    CLIENT(1, "客户"),
    ADMIN(2, "项目管理员"),
    ANNOTATOR(3, "标注员"),
    AUDITOR(4, "审核员");

    private final Integer code;
    private final String desc;

    RoleEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static RoleEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (RoleEnum role : values()) {
            if (role.getCode().equals(code)) {
                return role;
            }
        }
        return null;
    }
}
