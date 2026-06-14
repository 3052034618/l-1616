package com.datalabel.service.impl;

import com.datalabel.common.ResultCode;
import com.datalabel.dto.AnnotationSubmitDTO;
import com.datalabel.dto.PageQueryDTO;
import com.datalabel.dto.TaskAssignDTO;
import com.datalabel.entity.AnnotationResult;
import com.datalabel.entity.AnnotationTask;
import com.datalabel.entity.Project;
import com.datalabel.entity.User;
import com.datalabel.enums.MessageTypeEnum;
import com.datalabel.enums.RoleEnum;
import com.datalabel.enums.TaskStatusEnum;
import com.datalabel.exception.BusinessException;
import com.datalabel.repository.AnnotationResultRepository;
import com.datalabel.repository.AnnotationTaskRepository;
import com.datalabel.repository.UserRepository;
import com.datalabel.service.NotificationService;
import com.datalabel.service.ProjectService;
import com.datalabel.service.TaskService;
import com.datalabel.service.UserService;
import com.datalabel.vo.AnnotationResultVO;
import com.datalabel.vo.AnnotationTaskVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TaskServiceImpl implements TaskService {

    private static final int DEFAULT_MAX_LOAD = 10;
    private static final double ACCURACY_WEIGHT = 0.5;
    private static final double LOAD_WEIGHT = 0.3;
    private static final double CREDIT_WEIGHT = 0.2;

    @Autowired
    private AnnotationTaskRepository annotationTaskRepository;

    @Autowired
    private AnnotationResultRepository annotationResultRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private NotificationService notificationService;

    @Override
    public Page<AnnotationTaskVO> listTasks(PageQueryDTO dto, Long projectId, TaskStatusEnum status) {
        Pageable pageable = PageRequest.of(
                dto.getPageNum() - 1,
                dto.getPageSize(),
                Sort.by(Sort.Direction.DESC, "createTime")
        );

        Specification<AnnotationTask> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (projectId != null) {
                predicates.add(criteriaBuilder.equal(root.get("projectId"), projectId));
            }

            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }

            if (StringUtils.hasText(dto.getKeyword())) {
                String keyword = "%" + dto.getKeyword() + "%";
                predicates.add(criteriaBuilder.like(root.get("dataName"), keyword));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        Page<AnnotationTask> taskPage = annotationTaskRepository.findAll(spec, pageable);
        return taskPage.map(this::convertToVO);
    }

    @Override
    public AnnotationTaskVO getTaskById(Long id) {
        AnnotationTask task = annotationTaskRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND));
        return convertToVO(task);
    }

    @Override
    @Transactional
    public Map<String, Object> assignTasks(TaskAssignDTO dto) {
        if (dto.getTaskIds() == null || dto.getTaskIds().isEmpty()) {
            throw new BusinessException("任务ID列表不能为空");
        }
        if (dto.getAnnotatorId() == null) {
            throw new BusinessException("标注员ID不能为空");
        }

        User annotator = userRepository.findById(dto.getAnnotatorId())
                .orElseThrow(() -> new BusinessException(ResultCode.USER_NOT_FOUND));

        if (annotator.getRole() != RoleEnum.ANNOTATOR) {
            throw new BusinessException("该用户不是标注员");
        }

        int successCount = 0;
        List<Long> failedIds = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (Long taskId : dto.getTaskIds()) {
            try {
                AnnotationTask task = annotationTaskRepository.findById(taskId).orElse(null);
                if (task == null) {
                    failedIds.add(taskId);
                    continue;
                }
                if (task.getStatus() != TaskStatusEnum.PENDING && task.getStatus() != TaskStatusEnum.REJECTED) {
                    failedIds.add(taskId);
                    continue;
                }

                task.setAnnotatorId(dto.getAnnotatorId());
                task.setStatus(TaskStatusEnum.ASSIGNED);
                task.setAssignedTime(now);
                annotationTaskRepository.save(task);

                notificationService.sendNotification(
                        dto.getAnnotatorId(),
                        MessageTypeEnum.TASK_ASSIGNED,
                        "新任务分配",
                        "您有一个新的标注任务待领取，任务ID：" + taskId,
                        taskId
                );

                successCount++;
            } catch (Exception e) {
                failedIds.add(taskId);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("successCount", successCount);
        result.put("failedIds", failedIds);
        result.put("annotatorId", dto.getAnnotatorId());
        result.put("annotatorName", annotator.getRealName() != null ? annotator.getRealName() : annotator.getUsername());
        return result;
    }

    @Override
    @Transactional
    public List<Map<String, Object>> smartAssignTasks(Long projectId, Integer count) {
        Project project = projectService.getProjectEntityById(projectId);

        List<AnnotationTask> pendingTasks = annotationTaskRepository
                .findByProjectIdAndStatus(projectId, TaskStatusEnum.PENDING);

        if (pendingTasks.isEmpty()) {
            throw new BusinessException("没有待分配的任务");
        }

        int assignCount = (count == null || count <= 0) ? pendingTasks.size() : Math.min(count, pendingTasks.size());
        List<AnnotationTask> tasksToAssign = pendingTasks.subList(0, assignCount);

        String projectSkill = project.getAnnotationType() != null ? project.getAnnotationType().getDesc() : "";
        List<User> eligibleAnnotators = getEligibleAnnotators(projectSkill);

        if (eligibleAnnotators.isEmpty()) {
            throw new BusinessException("没有符合条件的标注员");
        }

        Map<Long, Integer> annotatorLoadMap = new HashMap<>();
        for (User annotator : eligibleAnnotators) {
            long currentLoad = annotationTaskRepository.countByAnnotatorIdAndStatusIn(
                    annotator.getId(),
                    Arrays.asList(TaskStatusEnum.ASSIGNED, TaskStatusEnum.IN_PROGRESS)
            );
            annotatorLoadMap.put(annotator.getId(), (int) currentLoad);
        }

        List<User> sortedAnnotators = eligibleAnnotators.stream()
                .sorted((a, b) -> {
                    double scoreA = calculateAnnotatorScore(a, annotatorLoadMap.get(a.getId()));
                    double scoreB = calculateAnnotatorScore(b, annotatorLoadMap.get(b.getId()));
                    return Double.compare(scoreB, scoreA);
                })
                .collect(Collectors.toList());

        List<Map<String, Object>> assignResults = new ArrayList<>();
        int annotatorIndex = 0;
        LocalDateTime now = LocalDateTime.now();

        for (AnnotationTask task : tasksToAssign) {
            boolean assigned = false;
            int attempts = 0;

            while (!assigned && attempts < sortedAnnotators.size()) {
                User annotator = sortedAnnotators.get(annotatorIndex % sortedAnnotators.size());
                int currentLoad = annotatorLoadMap.get(annotator.getId());
                int maxLoad = getAnnotatorMaxLoad(annotator);

                if (currentLoad < maxLoad) {
                    task.setAnnotatorId(annotator.getId());
                    task.setStatus(TaskStatusEnum.ASSIGNED);
                    task.setAssignedTime(now);
                    annotationTaskRepository.save(task);

                    annotatorLoadMap.put(annotator.getId(), currentLoad + 1);

                    notificationService.sendNotification(
                            annotator.getId(),
                            MessageTypeEnum.TASK_ASSIGNED,
                            "新任务分配",
                            "系统为您智能分配了一个标注任务，任务ID：" + task.getId(),
                            task.getId()
                    );

                    Map<String, Object> result = new HashMap<>();
                    result.put("taskId", task.getId());
                    result.put("annotatorId", annotator.getId());
                    result.put("annotatorName", annotator.getRealName() != null ? annotator.getRealName() : annotator.getUsername());
                    assignResults.add(result);
                    assigned = true;
                }

                annotatorIndex++;
                attempts++;
            }

            if (!assigned) {
                Map<String, Object> result = new HashMap<>();
                result.put("taskId", task.getId());
                result.put("annotatorId", null);
                result.put("annotatorName", "分配失败：所有标注员已满负载");
                assignResults.add(result);
            }
        }

        return assignResults;
    }

    @Override
    @Transactional
    public AnnotationTaskVO claimTask(Long taskId) {
        User currentUser = getCurrentUserEntity();

        if (currentUser.getRole() != RoleEnum.ANNOTATOR) {
            throw new BusinessException("只有标注员可以领取任务");
        }

        AnnotationTask task = annotationTaskRepository.findById(taskId)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND));

        if (task.getStatus() != TaskStatusEnum.PENDING && task.getStatus() != TaskStatusEnum.ASSIGNED) {
            throw new BusinessException("任务状态不允许领取");
        }

        if (task.getStatus() == TaskStatusEnum.ASSIGNED
                && task.getAnnotatorId() != null
                && !task.getAnnotatorId().equals(currentUser.getId())) {
            throw new BusinessException("该任务已分配给其他标注员");
        }

        task.setAnnotatorId(currentUser.getId());
        task.setStatus(TaskStatusEnum.IN_PROGRESS);
        task.setAssignedTime(LocalDateTime.now());
        task = annotationTaskRepository.save(task);

        return convertToVO(task);
    }

    @Override
    @Transactional
    public AnnotationTaskVO submitAnnotation(AnnotationSubmitDTO dto) {
        User currentUser = getCurrentUserEntity();

        if (currentUser.getRole() != RoleEnum.ANNOTATOR) {
            throw new BusinessException("只有标注员可以提交标注结果");
        }

        AnnotationTask task = annotationTaskRepository.findById(dto.getTaskId())
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND));

        if (task.getStatus() != TaskStatusEnum.IN_PROGRESS) {
            throw new BusinessException("任务状态不允许提交");
        }

        if (task.getAnnotatorId() == null || !task.getAnnotatorId().equals(currentUser.getId())) {
            throw new BusinessException("您不是该任务的标注员");
        }

        AnnotationResult result = new AnnotationResult();
        result.setTaskId(dto.getTaskId());
        result.setAnnotatorId(currentUser.getId());
        result.setAnnotationData(dto.getAnnotationData());
        result.setAnnotationDuration(dto.getAnnotationDuration());
        annotationResultRepository.save(result);

        LocalDateTime now = LocalDateTime.now();
        task.setStatus(TaskStatusEnum.SUBMITTED);
        task.setSubmitTime(now);
        task = annotationTaskRepository.save(task);

        return convertToVO(task);
    }

    @Override
    public List<AnnotationTaskVO> getMyTasks(TaskStatusEnum status) {
        User currentUser = getCurrentUserEntity();

        List<AnnotationTask> tasks;
        if (status != null) {
            tasks = annotationTaskRepository.findByAnnotatorIdAndStatus(currentUser.getId(), status);
        } else {
            tasks = annotationTaskRepository.findByAnnotatorId(currentUser.getId());
        }

        return tasks.stream()
                .sorted(Comparator.comparing(AnnotationTask::getCreateTime).reversed())
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AnnotationTaskVO> getAuditTasks(TaskStatusEnum status) {
        User currentUser = getCurrentUserEntity();

        if (currentUser.getRole() != RoleEnum.AUDITOR && currentUser.getRole() != RoleEnum.ADMIN) {
            throw new BusinessException("只有审核员或管理员可以查看审核任务");
        }

        List<AnnotationTask> tasks;
        TaskStatusEnum queryStatus = status != null ? status : TaskStatusEnum.SUBMITTED;

        if (currentUser.getRole() == RoleEnum.AUDITOR) {
            tasks = annotationTaskRepository.findByAuditorIdAndStatus(currentUser.getId(), queryStatus);
            if (tasks.isEmpty()) {
                tasks = annotationTaskRepository.findByProjectIdAndStatus(null, queryStatus).stream()
                        .filter(t -> t.getAuditorId() == null)
                        .collect(Collectors.toList());
            }
        } else {
            tasks = annotationTaskRepository.findAll().stream()
                    .filter(t -> t.getStatus() == queryStatus)
                    .collect(Collectors.toList());
        }

        return tasks.stream()
                .sorted(Comparator.comparing(AnnotationTask::getSubmitTime, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void updateTaskStatus(Long taskId, TaskStatusEnum status) {
        AnnotationTask task = annotationTaskRepository.findById(taskId)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND));

        task.setStatus(status);

        if (status == TaskStatusEnum.AUDITING || status == TaskStatusEnum.PASSED || status == TaskStatusEnum.REJECTED) {
            task.setAuditTime(LocalDateTime.now());
        }

        annotationTaskRepository.save(task);
    }

    private List<User> getEligibleAnnotators(String projectSkill) {
        Specification<User> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("role"), RoleEnum.ANNOTATOR));
            predicates.add(criteriaBuilder.equal(root.get("status"), 1));
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        List<User> allAnnotators = userRepository.findAll(spec);

        return allAnnotators.stream()
                .filter(user -> {
                    if (!StringUtils.hasText(projectSkill)) {
                        return true;
                    }
                    if (!StringUtils.hasText(user.getSkills())) {
                        return false;
                    }
                    return user.getSkills().toLowerCase().contains(projectSkill.toLowerCase());
                })
                .collect(Collectors.toList());
    }

    private double calculateAnnotatorScore(User annotator, int currentLoad) {
        double accuracyScore = (annotator.getAvgAccuracy() != null ? annotator.getAvgAccuracy() : 0.0) * ACCURACY_WEIGHT;
        int maxLoad = getAnnotatorMaxLoad(annotator);
        double loadScore = (1.0 - (double) currentLoad / maxLoad) * LOAD_WEIGHT;
        double creditScore = (annotator.getCreditScore() != null ? annotator.getCreditScore() : 0.0) / 100.0 * CREDIT_WEIGHT;
        return accuracyScore + loadScore + creditScore;
    }

    private int getAnnotatorMaxLoad(User annotator) {
        Integer level = annotator.getExperienceLevel();
        if (level == null) {
            return DEFAULT_MAX_LOAD;
        }
        switch (level) {
            case 1:
                return 5;
            case 2:
                return 10;
            case 3:
                return 15;
            default:
                return DEFAULT_MAX_LOAD;
        }
    }

    private User getCurrentUserEntity() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof User)) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        User principal = (User) authentication.getPrincipal();
        return userRepository.findById(principal.getId())
                .orElseThrow(() -> new BusinessException(ResultCode.USER_NOT_FOUND));
    }

    private AnnotationTaskVO convertToVO(AnnotationTask task) {
        AnnotationTaskVO vo = new AnnotationTaskVO();
        BeanUtils.copyProperties(task, vo);

        if (task.getStatus() != null) {
            vo.setStatusDesc(task.getStatus().getDesc());
        }

        try {
            Project project = projectService.getProjectEntityById(task.getProjectId());
            vo.setProjectName(project.getName());
        } catch (Exception e) {
            vo.setProjectName("未知项目");
        }

        if (task.getAnnotatorId() != null) {
            try {
                User annotator = userRepository.findById(task.getAnnotatorId()).orElse(null);
                if (annotator != null) {
                    vo.setAnnotatorName(annotator.getRealName() != null ? annotator.getRealName() : annotator.getUsername());
                }
            } catch (Exception ignored) {
            }
        }

        if (task.getAuditorId() != null) {
            try {
                User auditor = userRepository.findById(task.getAuditorId()).orElse(null);
                if (auditor != null) {
                    vo.setAuditorName(auditor.getRealName() != null ? auditor.getRealName() : auditor.getUsername());
                }
            } catch (Exception ignored) {
            }
        }

        Optional<AnnotationResult> latestResult = annotationResultRepository
                .findTopByTaskIdOrderByCreateTimeDesc(task.getId());
        latestResult.ifPresent(result -> vo.setCurrentResult(convertResultToVO(result)));

        return vo;
    }

    private AnnotationResultVO convertResultToVO(AnnotationResult result) {
        AnnotationResultVO vo = new AnnotationResultVO();
        BeanUtils.copyProperties(result, vo);

        if (result.getAnnotatorId() != null) {
            try {
                User annotator = userRepository.findById(result.getAnnotatorId()).orElse(null);
                if (annotator != null) {
                    vo.setAnnotatorName(annotator.getRealName() != null ? annotator.getRealName() : annotator.getUsername());
                }
            } catch (Exception ignored) {
            }
        }

        return vo;
    }
}
