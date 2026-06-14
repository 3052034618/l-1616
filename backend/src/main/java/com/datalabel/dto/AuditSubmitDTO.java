package com.datalabel.dto;

import com.datalabel.enums.AuditResultEnum;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class AuditSubmitDTO {

    @NotNull(message = "任务ID不能为空")
    private Long taskId;

    @NotNull(message = "审核结果不能为空")
    private AuditResultEnum result;

    private Double accuracy;

    private String comment;

    private String defectDetails;
}
