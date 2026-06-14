package com.datalabel.repository;

import com.datalabel.entity.OperationStatistics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface OperationStatisticsRepository extends JpaRepository<OperationStatistics, Long>, JpaSpecificationExecutor<OperationStatistics> {

    List<OperationStatistics> findByProjectId(Long projectId);

    List<OperationStatistics> findByStatisticsDate(LocalDate statisticsDate);

    Optional<OperationStatistics> findByStatisticsDateAndProjectId(LocalDate statisticsDate, Long projectId);

    List<OperationStatistics> findByProjectIdAndStatisticsDateBetween(Long projectId, LocalDate startDate, LocalDate endDate);
}
