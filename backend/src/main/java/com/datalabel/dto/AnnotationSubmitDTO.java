package com.datalabel.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class AnnotationSubmitDTO {

    @NotNull(message = "任务ID不能为空")
    private Long taskId;

    @NotBlank(message = "标注结果不能为空")
    private String annotationData;

    private Long annotationDuration;
}
