package com.datalabel.service;

import com.datalabel.entity.OperationStatistics;
import com.datalabel.vo.ProjectStatisticsVO;
import com.datalabel.vo.StatisticsVO;

import java.time.LocalDate;
import java.util.List;

public interface StatisticsService {

    StatisticsVO getOverviewStatistics();

    ProjectStatisticsVO getProjectStatistics(Long projectId);

    List<OperationStatistics> getDailyStatistics(LocalDate startDate, LocalDate endDate);

    void generateMonthlyStatistics();
}
