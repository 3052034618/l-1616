package com.datalabel.vo;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class StatisticsVO {

    private LocalDate statisticsDate;

    private Integer totalProjects;

    private Integer totalTasks;

    private Integer completedTasks;

    private Integer totalAnnotators;

    private Integer totalAuditors;

    private Double platformAvgAccuracy;

    private Double onTimeDeliveryRate;

    private List<ProjectStatisticsVO> projectStats;
}
