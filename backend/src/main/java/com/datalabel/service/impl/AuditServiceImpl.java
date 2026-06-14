package com.datalabel.service.impl;

import com.datalabel.common.ResultCode;
import com.datalabel.dto.AuditSubmitDTO;
import com.datalabel.dto.PageQueryDTO;
import com.datalabel.entity.AnnotationTask;
import com.datalabel.entity.AuditRecord;
import com.datalabel.entity.Project;
import com.datalabel.entity.User;
import com.datalabel.enums.AuditResultEnum;
import com.datalabel.enums.MessageTypeEnum;
import com.datalabel.enums.RoleEnum;
import com.datalabel.enums.TaskStatusEnum;
import com.datalabel.exception.BusinessException;
import com.datalabel.repository.AnnotationTaskRepository;
import com.datalabel.repository.AuditRecordRepository;
import com.datalabel.repository.UserRepository;
import com.datalabel.service.AuditService;
import com.datalabel.service.NotificationService;
import com.datalabel.service.ProjectService;
import com.datalabel.service.TaskService;
import com.datalabel.service.UserService;
import com.datalabel.vo.AuditRecordVO;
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
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AuditServiceImpl implements AuditService {

    private static final int MAX_RETRY_COUNT = 3;

    @Autowired
    private AuditRecordRepository auditRecordRepository;

    @Autowired
    private AnnotationTaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskService taskService;

    @Autowired
    private UserService userService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private NotificationService notificationService;

    @Override
    public Page<AuditRecordVO> listAuditRecords(PageQueryDTO dto, Long projectId) {
        Pageable pageable = PageRequest.of(
                dto.getPageNum() - 1,
                dto.getPageSize(),
                Sort.by(Sort.Direction.DESC, "createTime")
        );

        Specification<AuditRecord> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (projectId != null) {
                List<AnnotationTask> tasks = taskRepository.findByProjectId(projectId);
                List<Long> taskIds = tasks.stream().map(AnnotationTask::getId).collect(Collectors.toList());
                if (!taskIds.isEmpty()) {
                    predicates.add(root.get("taskId").in(taskIds));
                } else {
                    predicates.add(criteriaBuilder.disjunction());
                }
            }

            if (StringUtils.hasText(dto.getKeyword())) {
                String keyword = "%" + dto.getKeyword() + "%";
                predicates.add(criteriaBuilder.like(root.get("comment"), keyword));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        Page<AuditRecord> page = auditRecordRepository.findAll(spec, pageable);
        return page.map(this::convertToVO);
    }

    @Override
    @Transactional
    public AuditRecordVO submitAudit(AuditSubmitDTO dto) {
        AnnotationTask task = taskService.getTaskEntityById(dto.getTaskId());

        if (task.getStatus() != TaskStatusEnum.SUBMITTED && task.getStatus() != TaskStatusEnum.AUDITING) {
            throw new BusinessException("当前任务状态不允许审核");
        }

        User currentUser = getCurrentUserEntity();

        AuditRecord auditRecord = new AuditRecord();
        auditRecord.setTaskId(dto.getTaskId());
        auditRecord.setAuditorId(currentUser.getId());
        auditRecord.setResult(dto.getResult());
        auditRecord.setAccuracy(dto.getAccuracy());
        auditRecord.setComment(dto.getComment());
        auditRecord.setDefectDetails(dto.getDefectDetails());
        auditRecord = auditRecordRepository.save(auditRecord);

        taskService.updateTaskAuditor(dto.getTaskId(), currentUser.getId());

        AuditResultEnum result = dto.getResult();
        if (result == AuditResultEnum.PASSED) {
            taskService.updateTaskStatus(dto.getTaskId(), TaskStatusEnum.PASSED);
            if (task.getAnnotatorId() != null) {
                Double accuracy = dto.getAccuracy() != null ? dto.getAccuracy() : 1.0;
                userService.updateUserPerformance(task.getAnnotatorId(), accuracy);
                userService.updateCreditScore(task.getAnnotatorId(), 2);
            }
            if (task.getAnnotatorId() != null) {
                notificationService.sendNotification(
                        task.getAnnotatorId(),
                        MessageTypeEnum.AUDIT_RESULT,
                        "审核通过通知",
                        "您提交的任务审核已通过",
                        dto.getTaskId()
                );
            }
        } else if (result == AuditResultEnum.REJECTED) {
            int newRetryCount = task.getRetryCount() + 1;
            taskService.updateTaskRetryCount(dto.getTaskId(), newRetryCount);

            if (newRetryCount >= MAX_RETRY_COUNT) {
                taskService.updateTaskStatus(dto.getTaskId(), TaskStatusEnum.REJECTED);
            } else {
                taskService.updateTaskStatus(dto.getTaskId(), TaskStatusEnum.REJECTED);
            }

            if (task.getAnnotatorId() != null) {
                userService.updateCreditScore(task.getAnnotatorId(), -3);
                notificationService.sendNotification(
                        task.getAnnotatorId(),
                        MessageTypeEnum.AUDIT_RESULT,
                        "审核拒绝通知",
                        "您提交的任务审核未通过，原因：" + (dto.getComment() != null ? dto.getComment() : "请重新标注"),
                        dto.getTaskId()
                );
            }
        } else if (result == AuditResultEnum.NEED_REVIEW) {
            taskService.updateTaskStatus(dto.getTaskId(), TaskStatusEnum.AUDITING);

            Project project = projectService.getProjectEntityById(task.getProjectId());
            if (project.getAdminId() != null) {
                notificationService.sendNotification(
                        project.getAdminId(),
                        MessageTypeEnum.QUALITY_WARNING,
                        "任务复核通知",
                        "任务需要复核，请管理员处理",
                        dto.getTaskId()
                );
            }
        }

        return convertToVO(auditRecord);
    }

    @Override
    public List<AuditRecordVO> getMyAuditRecords() {
        User currentUser = getCurrentUserEntity();
        List<AuditRecord> records = auditRecordRepository.findByAuditorId(currentUser.getId());
        return records.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Map<String, Object> randomSampling(Long projectId, Integer sampleCount) {
        Project project = projectService.getProjectEntityById(projectId);

        List<AnnotationTask> completedTasks = taskService.getTasksByProjectAndStatus(projectId, TaskStatusEnum.PASSED);
        if (completedTasks.isEmpty()) {
            throw new BusinessException("该项目暂无已完成任务可抽检");
        }

        Collections.shuffle(completedTasks);
        int count = Math.min(sampleCount, completedTasks.size());
        List<AnnotationTask> sampledTasks = completedTasks.subList(0, count);

        User currentUser = getCurrentUserEntity();
        List<AnnotationTask> auditingTasks = new ArrayList<>();

        for (AnnotationTask task : sampledTasks) {
            task.setStatus(TaskStatusEnum.AUDITING);
            task.setAuditorId(currentUser.getId());
            taskRepository.save(task);
            auditingTasks.add(task);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("totalSampled", count);
        result.put("tasks", auditingTasks);

        return result;
    }

    @Override
    public Double calculateTaskAccuracy(Long taskId) {
        List<AuditRecord> records = auditRecordRepository.findByTaskIdOrderByCreateTimeDesc(taskId);
        if (records.isEmpty()) {
            return 0.0;
        }

        AuditRecord latestRecord = records.get(0);
        if (latestRecord.getAccuracy() != null) {
            BigDecimal bd = BigDecimal.valueOf(latestRecord.getAccuracy());
            bd = bd.setScale(2, RoundingMode.HALF_UP);
            return bd.doubleValue();
        }

        return latestRecord.getResult() == AuditResultEnum.PASSED ? 1.0 : 0.0;
    }

    @Override
    public Double calculateProjectAccuracy(Long projectId) {
        List<AnnotationTask> tasks = taskRepository.findByProjectId(projectId);
        if (tasks.isEmpty()) {
            return 0.0;
        }

        double totalAccuracy = 0.0;
        int auditedCount = 0;

        for (AnnotationTask task : tasks) {
            if (task.getStatus() == TaskStatusEnum.PASSED || task.getStatus() == TaskStatusEnum.REJECTED) {
                Double taskAccuracy = calculateTaskAccuracy(task.getId());
                if (taskAccuracy != null) {
                    totalAccuracy += taskAccuracy;
                    auditedCount++;
                }
            }
        }

        if (auditedCount == 0) {
            return 0.0;
        }

        BigDecimal bd = BigDecimal.valueOf(totalAccuracy / auditedCount);
        bd = bd.setScale(2, RoundingMode.HALF_UP);
        return bd.doubleValue();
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

    private AuditRecordVO convertToVO(AuditRecord record) {
        AuditRecordVO vo = new AuditRecordVO();
        BeanUtils.copyProperties(record, vo);

        if (record.getResult() != null) {
            vo.setResultDesc(record.getResult().getDesc());
        }

        if (record.getAuditorId() != null) {
            userRepository.findById(record.getAuditorId()).ifPresent(u ->
                    vo.setAuditorName(u.getRealName() != null ? u.getRealName() : u.getUsername()));
        }

        if (record.getTaskId() != null) {
            taskRepository.findById(record.getTaskId()).ifPresent(t -> vo.setTaskDataName(t.getDataName()));
        }

        return vo;
    }
}
