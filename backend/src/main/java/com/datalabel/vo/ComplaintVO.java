package com.datalabel.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ComplaintVO {

    private Long id;

    private Long projectId;

    private String projectName;

    private Long taskId;

    private Long complainantId;

    private String complainantName;

    private Long respondentId;

    private String respondentName;

    private String reason;

    private Integer status;

    private String statusDesc;

    private Long handlerId;

    private String handlerName;

    private String handleResult;

    private LocalDateTime createTime;

    private LocalDateTime handleTime;
}
