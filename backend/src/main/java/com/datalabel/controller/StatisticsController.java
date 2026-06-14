package com.datalabel.controller;

import com.datalabel.common.Result;
import com.datalabel.entity.OperationStatistics;
import com.datalabel.service.StatisticsService;
import com.datalabel.vo.ProjectStatisticsVO;
import com.datalabel.vo.StatisticsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/overview")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public Result<StatisticsVO> getOverviewStatistics() {
        StatisticsVO vo = statisticsService.getOverviewStatistics();
        return Result.success(vo);
    }

    @GetMapping("/project/{projectId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public Result<ProjectStatisticsVO> getProjectStatistics(@PathVariable Long projectId) {
        ProjectStatisticsVO vo = statisticsService.getProjectStatistics(projectId);
        return Result.success(vo);
    }

    @GetMapping("/daily")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public Result<List<OperationStatistics>> getDailyStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<OperationStatistics> list = statisticsService.getDailyStatistics(startDate, endDate);
        return Result.success(list);
    }
}
