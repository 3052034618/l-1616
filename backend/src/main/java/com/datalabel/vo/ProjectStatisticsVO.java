package com.datalabel.vo;

import lombok.Data;

@Data
public class ProjectStatisticsVO {

    private Long projectId;

    private String projectName;

    private Integer totalCount;

    private Integer passedCount;

    private Integer rejectedCount;

    private Double avgAccuracy;

    private Double avgDuration;

    private Double onTimeDeliveryRate;
}
