package com.datalabel.enums;

import lombok.Getter;

@Getter
public enum ProjectStatusEnum {

    DRAFT(1, "草稿"),
    PUBLISHED(2, "已发布"),
    IN_PROGRESS(3, "进行中"),
    COMPLETED(4, "已完成"),
    CANCELLED(5, "已取消");

    private final Integer code;
    private final String desc;

    ProjectStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static ProjectStatusEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ProjectStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
