package com.datalabel.enums;

import lombok.Getter;

@Getter
public enum AnnotationTypeEnum {

    CLASSIFICATION(1, "分类"),
    BOUNDING_BOX(2, "边界框"),
    SEGMENTATION(3, "分割"),
    KEYPOINT(4, "关键点"),
    TRANSCRIPTION(5, "转写");

    private final Integer code;
    private final String desc;

    AnnotationTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static AnnotationTypeEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (AnnotationTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
