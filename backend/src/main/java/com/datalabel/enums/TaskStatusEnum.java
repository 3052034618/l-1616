package com.datalabel.enums;

import lombok.Getter;

@Getter
public enum TaskStatusEnum {

    PENDING(1, "待分配"),
    ASSIGNED(2, "已分配待领取"),
    IN_PROGRESS(3, "标注中"),
    SUBMITTED(4, "已提交待审核"),
    AUDITING(5, "审核中"),
    PASSED(6, "审核通过"),
    REJECTED(7, "已退回"),
    COMPLETED(8, "已完成");

    private final Integer code;
    private final String desc;

    TaskStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static TaskStatusEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (TaskStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
