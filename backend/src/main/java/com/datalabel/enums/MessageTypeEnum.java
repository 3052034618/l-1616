package com.datalabel.enums;

import lombok.Getter;

@Getter
public enum MessageTypeEnum {

    TASK_ASSIGNED(1, "任务分配"),
    TASK_SUBMITTED(2, "任务提交"),
    AUDIT_RESULT(3, "审核结果"),
    QUALITY_WARNING(4, "质量预警"),
    COMPLAINT(5, "投诉通知"),
    SYSTEM(6, "系统通知");

    private final Integer code;
    private final String desc;

    MessageTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static MessageTypeEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (MessageTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
