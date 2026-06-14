package com.datalabel.vo;

import com.datalabel.enums.AuditResultEnum;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AuditRecordVO {

    private Long id;

    private Long taskId;

    private String taskDataName;

    private Long auditorId;

    private String auditorName;

    private AuditResultEnum result;

    private String resultDesc;

    private Double accuracy;

    private String comment;

    private String defectDetails;

    private LocalDateTime createTime;
}
