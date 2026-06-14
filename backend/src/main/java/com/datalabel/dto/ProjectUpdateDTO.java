package com.datalabel.dto;

import com.datalabel.enums.ProjectStatusEnum;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ProjectUpdateDTO {

    private String name;

    private String description;

    private String specification;

    private LocalDateTime deadline;

    private ProjectStatusEnum status;

    private Double accuracyThreshold;

    private Long adminId;
}
