package com.datalabel.vo;

import com.datalabel.enums.AnnotationTypeEnum;
import com.datalabel.enums.DataTypeEnum;
import com.datalabel.enums.ProjectStatusEnum;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ProjectVO {

    private Long id;

    private String name;

    private String description;

    private Long clientId;

    private String clientName;

    private Long adminId;

    private String adminName;

    private DataTypeEnum dataType;

    private String dataTypeDesc;

    private AnnotationTypeEnum annotationType;

    private String annotationTypeDesc;

    private String specification;

    private Long templateId;

    private String templateName;

    private Integer totalTaskCount;

    private Integer completedTaskCount;

    private Double progress;

    private Double accuracyThreshold;

    private Double avgAccuracy;

    private ProjectStatusEnum status;

    private String statusDesc;

    private LocalDateTime deadline;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
