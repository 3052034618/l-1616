package com.datalabel.dto;

import com.datalabel.enums.AnnotationTypeEnum;
import com.datalabel.enums.DataTypeEnum;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Data
public class ProjectCreateDTO {

    @NotBlank(message = "项目名称不能为空")
    private String name;

    private String description;

    private DataTypeEnum dataType;

    private AnnotationTypeEnum annotationType;

    private String specification;

    private LocalDateTime deadline;

    private Double accuracyThreshold;
}
