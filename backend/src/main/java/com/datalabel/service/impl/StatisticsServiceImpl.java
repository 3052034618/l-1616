package com.datalabel.service.impl;

import com.datalabel.common.ResultCode;
import com.datalabel.entity.AnnotationResult;
import com.datalabel.entity.AnnotationTask;
import com.datalabel.entity.OperationStatistics;
import com.datalabel.entity.Project;
import com.datalabel.entity.User;
import com.datalabel.enums.RoleEnum;
import com.datalabel.enums.TaskStatusEnum;
import com.datalabel.exception.BusinessException;
import com.datalabel.repository.AnnotationResultRepository;
import com.datalabel.repository.AnnotationTaskRepository;
import com.datalabel.repository.OperationStatisticsRepository;
import com.datalabel.repository.ProjectRepository;
import com.datalabel.repository.UserRepository;
import com.datalabel.service.AuditService;
import com.datalabel.service.ProjectService;
import com.datalabel.service.StatisticsService;
import com.datalabel.vo.ProjectStatisticsVO;
import com.datalabel.vo.StatisticsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private AnnotationTaskRepository taskRepository;

    @Autowired
    private AnnotationResultRepository resultRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OperationStatisticsRepository statisticsRepository;

    @Autowired
    private AuditService auditService;

    @Autowired
    private ProjectService projectService;

    @Override
    public StatisticsVO getOverviewStatistics() {
        StatisticsVO vo = new StatisticsVO();
        vo.setStatisticsDate(LocalDate.now());

        List<Project> allProjects = projectRepository.findAll();
        vo.setTotalProjects(allProjects.size());

        List<AnnotationTask> allTasks = taskRepository.findAll();
        vo.setTotalTasks(allTasks.size());

        long completedCount = allTasks.stream()
                .filter(t -> t.getStatus() == TaskStatusEnum.PASSED || t.getStatus() == TaskStatusEnum.COMPLETED)
                .count();
        vo.setCompletedTasks((int) completedCount);

        Specification<User> annotatorSpec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("role"), RoleEnum.ANNOTATOR));
            predicates.add(cb.equal(root.get("status"), 1));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        vo.setTotalAnnotators((int) userRepository.count(annotatorSpec));

        Specification<User> auditorSpec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("role"), RoleEnum.AUDITOR));
            predicates.add(cb.equal(root.get("status"), 1));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        vo.setTotalAuditors((int) userRepository.count(auditorSpec));

        if (!allProjects.isEmpty()) {
            double totalAccuracy = 0.0;
            int validProjectCount = 0;
            for (Project project : allProjects) {
                Double projectAccuracy = auditService.calculateProjectAccuracy(project.getId());
                if (projectAccuracy != null && projectAccuracy > 0) {
                    totalAccuracy += projectAccuracy;
                    validProjectCount++;
                }
            }
            if (validProjectCount > 0) {
                BigDecimal bd = BigDecimal.valueOf(totalAccuracy / validProjectCount);
                bd = bd.setScale(2, RoundingMode.HALF_UP);
                vo.setPlatformAvgAccuracy(bd.doubleValue());
            } else {
                vo.setPlatformAvgAccuracy(0.0);
            }
        } else {
            vo.setPlatformAvgAccuracy(0.0);
        }

        vo.setOnTimeDeliveryRate(calculateOnTimeDeliveryRate(allTasks));

        List<ProjectStatisticsVO> projectStats = new ArrayList<>();
        for (Project project : allProjects) {
            projectStats.add(getProjectStatistics(project.getId()));
        }
        vo.setProjectStats(projectStats);

        return vo;
    }

    @Override
    public ProjectStatisticsVO getProjectStatistics(Long projectId) {
        Project project = projectService.getProjectEntityById(projectId);

        ProjectStatisticsVO vo = new ProjectStatisticsVO();
        vo.setProjectId(project.getId());
        vo.setProjectName(project.getName());

        List<AnnotationTask> tasks = taskRepository.findByProjectId(projectId);
        vo.setTotalCount(tasks.size());

        int passedCount = 0;
        int rejectedCount = 0;
        double totalAccuracy = 0.0;
        int auditedCount = 0;
        long totalDuration = 0;
        int resultCount = 0;

        for (AnnotationTask task : tasks) {
            if (task.getStatus() == TaskStatusEnum.PASSED) {
                passedCount++;
            }
            if (task.getStatus() == TaskStatusEnum.REJECTED) {
                rejectedCount++;
            }
            if (task.getStatus() == TaskStatusEnum.PASSED || task.getStatus() == TaskStatusEnum.REJECTED) {
                Double taskAccuracy = auditService.calculateTaskAccuracy(task.getId());
                if (taskAccuracy != null) {
                    totalAccuracy += taskAccuracy;
                    auditedCount++;
                }
            }

            Optional<AnnotationResult> resultOpt = resultRepository.findTopByTaskIdOrderByCreateTimeDesc(task.getId());
            if (resultOpt.isPresent() && resultOpt.get().getAnnotationDuration() != null) {
                totalDuration += resultOpt.get().getAnnotationDuration();
                resultCount++;
            }
        }

        vo.setPassedCount(passedCount);
        vo.setRejectedCount(rejectedCount);

        if (auditedCount > 0) {
            BigDecimal bd = BigDecimal.valueOf(totalAccuracy / auditedCount);
            bd = bd.setScale(2, RoundingMode.HALF_UP);
            vo.setAvgAccuracy(bd.doubleValue());
        } else {
            vo.setAvgAccuracy(0.0);
        }

        if (resultCount > 0) {
            BigDecimal bd = BigDecimal.valueOf((double) totalDuration / resultCount);
            bd = bd.setScale(2, RoundingMode.HALF_UP);
            vo.setAvgDuration(bd.doubleValue());
        } else {
            vo.setAvgDuration(0.0);
        }

        vo.setOnTimeDeliveryRate(calculateOnTimeDeliveryRate(tasks));

        return vo;
    }

    @Override
    public List<OperationStatistics> getDailyStatistics(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) {
            startDate = LocalDate.now().minusDays(30);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }

        List<OperationStatistics> result = new ArrayList<>();
        List<Project> allProjects = projectRepository.findAll();

        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            for (Project project : allProjects) {
                Optional<OperationStatistics> opt = statisticsRepository.findByStatisticsDateAndProjectId(date, project.getId());
                opt.ifPresent(result::add);
            }
        }

        return result;
    }

    @Override
    @Transactional
    @Scheduled(cron = "0 0 0 1 * ?")
    public void generateMonthlyStatistics() {
        LocalDate today = LocalDate.now();
        LocalDate firstDayOfLastMonth = today.minusMonths(1).withDayOfMonth(1);
        LocalDate lastDayOfLastMonth = today.minusMonths(1).withDayOfMonth(today.minusMonths(1).lengthOfMonth());

        List<Project> allProjects = projectRepository.findAll();

        for (Project project : allProjects) {
            LocalDateTime startDateTime = firstDayOfLastMonth.atStartOfDay();
            LocalDateTime endDateTime = lastDayOfLastMonth.atTime(23, 59, 59);

            List<AnnotationTask> projectTasks = taskRepository.findByProjectId(project.getId());

            int totalAnnotationCount = 0;
            int passedCount = 0;
            int rejectedCount = 0;
            double totalAccuracy = 0.0;
            int auditedCount = 0;
            long totalDuration = 0;
            int resultCount = 0;
            int onTimeCount = 0;

            for (AnnotationTask task : projectTasks) {
                LocalDateTime taskTime = task.getAuditTime() != null ? task.getAuditTime() : task.getSubmitTime();
                boolean inRange = taskTime != null && !taskTime.isBefore(startDateTime) && !taskTime.isAfter(endDateTime);

                if (inRange) {
                    totalAnnotationCount++;

                    if (task.getStatus() == TaskStatusEnum.PASSED) {
                        passedCount++;
                    }
                    if (task.getStatus() == TaskStatusEnum.REJECTED) {
                        rejectedCount++;
                    }
                    if (task.getStatus() == TaskStatusEnum.PASSED || task.getStatus() == TaskStatusEnum.REJECTED) {
                        Double taskAccuracy = auditService.calculateTaskAccuracy(task.getId());
                        if (taskAccuracy != null) {
                            totalAccuracy += taskAccuracy;
                            auditedCount++;
                        }
                    }

                    Optional<AnnotationResult> resultOpt = resultRepository.findTopByTaskIdOrderByCreateTimeDesc(task.getId());
                    if (resultOpt.isPresent() && resultOpt.get().getAnnotationDuration() != null) {
                        totalDuration += resultOpt.get().getAnnotationDuration();
                        resultCount++;
                    }

                    Project p = projectService.getProjectEntityById(project.getId());
                    if (p.getDeadline() != null && taskTime != null && !taskTime.isAfter(p.getDeadline())) {
                        onTimeCount++;
                    }
                }
            }

            OperationStatistics stats = new OperationStatistics();
            stats.setStatisticsDate(lastDayOfLastMonth);
            stats.setProjectId(project.getId());
            stats.setTotalAnnotationCount(totalAnnotationCount);
            stats.setPassedCount(passedCount);
            stats.setRejectedCount(rejectedCount);

            if (auditedCount > 0) {
                BigDecimal bd = BigDecimal.valueOf(totalAccuracy / auditedCount);
                bd = bd.setScale(2, RoundingMode.HALF_UP);
                stats.setAvgAccuracy(bd.doubleValue());
            }

            if (resultCount > 0) {
                BigDecimal bd = BigDecimal.valueOf((double) totalDuration / resultCount);
                bd = bd.setScale(2, RoundingMode.HALF_UP);
                stats.setAvgDuration(bd.doubleValue());
            }

            if (totalAnnotationCount > 0) {
                BigDecimal bd = BigDecimal.valueOf((double) onTimeCount / totalAnnotationCount);
                bd = bd.setScale(2, RoundingMode.HALF_UP);
                stats.setOnTimeDeliveryRate(bd.doubleValue());
            }

            statisticsRepository.save(stats);
        }
    }

    private Double calculateOnTimeDeliveryRate(List<AnnotationTask> tasks) {
        if (tasks == null || tasks.isEmpty()) {
            return 0.0;
        }

        int completedCount = 0;
        int onTimeCount = 0;
        Map<Long, Project> projectCache = new HashMap<>();

        for (AnnotationTask task : tasks) {
            if (task.getStatus() == TaskStatusEnum.PASSED || task.getStatus() == TaskStatusEnum.COMPLETED) {
                completedCount++;

                LocalDateTime taskTime = task.getAuditTime() != null ? task.getAuditTime() : task.getSubmitTime();
                if (taskTime != null) {
                    Project project = projectCache.get(task.getProjectId());
                    if (project == null) {
                        try {
                            project = projectService.getProjectEntityById(task.getProjectId());
                            projectCache.put(task.getProjectId(), project);
                        } catch (Exception e) {
                            continue;
                        }
                    }

                    if (project.getDeadline() != null && !taskTime.isAfter(project.getDeadline())) {
                        onTimeCount++;
                    }
                }
            }
        }

        if (completedCount == 0) {
            return 0.0;
        }

        BigDecimal bd = BigDecimal.valueOf((double) onTimeCount / completedCount);
        bd = bd.setScale(2, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }
}
