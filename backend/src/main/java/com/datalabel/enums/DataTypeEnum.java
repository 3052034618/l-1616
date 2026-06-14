package com.datalabel.enums;

import lombok.Getter;

@Getter
public enum DataTypeEnum {

    IMAGE(1, "图片"),
    TEXT(2, "文本"),
    AUDIO(3, "音频"),
    VIDEO(4, "视频");

    private final Integer code;
    private final String desc;

    DataTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static DataTypeEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (DataTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
