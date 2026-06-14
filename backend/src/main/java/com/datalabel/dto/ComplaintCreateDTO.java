package com.datalabel.dto;

import lombok.Data;

@Data
public class ComplaintCreateDTO {

    private Long projectId;

    private Long taskId;

    private Long respondentId;

    private String reason;
}
