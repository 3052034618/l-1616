package com.datalabel.vo;

import com.datalabel.enums.TaskStatusEnum;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AnnotationTaskVO {

    private Long id;

    private Long projectId;

    private String projectName;

    private String dataUrl;

    private String dataName;

    private String metadata;

    private TaskStatusEnum status;

    private String statusDesc;

    private Long annotatorId;

    private String annotatorName;

    private Long auditorId;

    private String auditorName;

    private LocalDateTime assignedTime;

    private LocalDateTime submitTime;

    private LocalDateTime auditTime;

    private Integer retryCount;

    private AnnotationResultVO currentResult;
}
