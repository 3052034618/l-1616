package com.datalabel.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AnnotationResultVO {

    private Long id;

    private Long taskId;

    private Long annotatorId;

    private String annotatorName;

    private String annotationData;

    private Long annotationDuration;

    private LocalDateTime createTime;
}
