package com.datalabel.service.impl;

import com.datalabel.common.ResultCode;
import com.datalabel.dto.PageQueryDTO;
import com.datalabel.dto.ProjectCreateDTO;
import com.datalabel.dto.ProjectUpdateDTO;
import com.datalabel.entity.AnnotationTask;
import com.datalabel.entity.AnnotationTemplate;
import com.datalabel.entity.AuditRecord;
import com.datalabel.entity.Project;
import com.datalabel.entity.User;
import com.datalabel.enums.AnnotationTypeEnum;
import com.datalabel.enums.DataTypeEnum;
import com.datalabel.enums.ProjectStatusEnum;
import com.datalabel.enums.RoleEnum;
import com.datalabel.enums.TaskStatusEnum;
import com.datalabel.exception.BusinessException;
import com.datalabel.repository.AnnotationTaskRepository;
import com.datalabel.repository.AnnotationTemplateRepository;
import com.datalabel.repository.AuditRecordRepository;
import com.datalabel.repository.ProjectRepository;
import com.datalabel.repository.UserRepository;
import com.datalabel.service.ProjectService;
import com.datalabel.vo.ProjectVO;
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
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProjectServiceImpl implements ProjectService {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private AnnotationTemplateRepository annotationTemplateRepository;

    @Autowired
    private AnnotationTaskRepository annotationTaskRepository;

    @Autowired
    private AuditRecordRepository auditRecordRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public Page<ProjectVO> listProjects(PageQueryDTO dto) {
        Pageable pageable = PageRequest.of(
                dto.getPageNum() - 1,
                dto.getPageSize(),
                Sort.by(Sort.Direction.DESC, "createTime")
        );

        User currentUser = getCurrentUserEntity();

        Specification<Project> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (currentUser.getRole() == RoleEnum.CLIENT) {
                predicates.add(criteriaBuilder.equal(root.get("clientId"), currentUser.getId()));
            }

            if (StringUtils.hasText(dto.getKeyword())) {
                String keyword = "%" + dto.getKeyword() + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(root.get("name"), keyword),
                        criteriaBuilder.like(root.get("description"), keyword)
                ));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        Page<Project> projectPage = projectRepository.findAll(spec, pageable);
        return projectPage.map(this::convertToVO);
    }

    @Override
    public ProjectVO getProjectById(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND));
        return convertToVO(project);
    }

    @Override
    @Transactional
    public ProjectVO createProject(ProjectCreateDTO dto) {
        User currentUser = getCurrentUserEntity();
        if (currentUser.getRole() != RoleEnum.CLIENT) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        Project project = new Project();
        BeanUtils.copyProperties(dto, project);
        project.setClientId(currentUser.getId());
        project.setStatus(ProjectStatusEnum.DRAFT);
        project.setTotalTaskCount(0);
        project.setCompletedTaskCount(0);

        if (project.getAccuracyThreshold() == null) {
            project.setAccuracyThreshold(0.9);
        }

        if (dto.getDataType() != null && dto.getAnnotationType() != null) {
            List<AnnotationTemplate> templates = annotationTemplateRepository
                    .findByDataTypeAndAnnotationType(dto.getDataType(), dto.getAnnotationType());
            if (!templates.isEmpty()) {
                project.setTemplateId(templates.get(0).getId());
            }
        }

        project = projectRepository.save(project);
        return convertToVO(project);
    }

    @Override
    @Transactional
    public ProjectVO updateProject(Long id, ProjectUpdateDTO dto) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND));

        User currentUser = getCurrentUserEntity();
        if (currentUser.getRole() == RoleEnum.CLIENT && !project.getClientId().equals(currentUser.getId())) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        if (StringUtils.hasText(dto.getName())) {
            project.setName(dto.getName());
        }
        if (dto.getDescription() != null) {
            project.setDescription(dto.getDescription());
        }
        if (dto.getSpecification() != null) {
            project.setSpecification(dto.getSpecification());
        }
        if (dto.getDeadline() != null) {
            project.setDeadline(dto.getDeadline());
        }
        if (dto.getStatus() != null) {
            project.setStatus(dto.getStatus());
        }
        if (dto.getAccuracyThreshold() != null) {
            project.setAccuracyThreshold(dto.getAccuracyThreshold());
        }
        if (dto.getAdminId() != null) {
            project.setAdminId(dto.getAdminId());
        }

        project = projectRepository.save(project);
        return convertToVO(project);
    }

    @Override
    @Transactional
    public void deleteProject(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND));

        User currentUser = getCurrentUserEntity();
        if (currentUser.getRole() == RoleEnum.CLIENT && !project.getClientId().equals(currentUser.getId())) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        projectRepository.delete(project);
    }

    @Override
    @Transactional
    public ProjectVO publishProject(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND));

        User currentUser = getCurrentUserEntity();
        if (currentUser.getRole() == RoleEnum.CLIENT && !project.getClientId().equals(currentUser.getId())) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        if (project.getStatus() != ProjectStatusEnum.DRAFT) {
            throw new BusinessException("只有草稿状态的项目可以发布");
        }

        project.setStatus(ProjectStatusEnum.PUBLISHED);
        project = projectRepository.save(project);
        return convertToVO(project);
    }

    @Override
    @Transactional
    public ProjectVO completeProject(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND));

        User currentUser = getCurrentUserEntity();
        if (currentUser.getRole() != RoleEnum.ADMIN) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        if (project.getStatus() != ProjectStatusEnum.IN_PROGRESS && project.getStatus() != ProjectStatusEnum.PUBLISHED) {
            throw new BusinessException("项目状态不允许完成");
        }

        updateProjectProgress(id);
        project.setStatus(ProjectStatusEnum.COMPLETED);
        project = projectRepository.save(project);
        return convertToVO(project);
    }

    @Override
    public List<ProjectVO> getClientProjects() {
        User currentUser = getCurrentUserEntity();
        List<Project> projects = projectRepository.findByClientId(currentUser.getId());
        return projects.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public List<AnnotationTemplate> getRecommendTemplates(DataTypeEnum dataType, AnnotationTypeEnum annotationType) {
        if (dataType != null && annotationType != null) {
            return annotationTemplateRepository.findByDataTypeAndAnnotationType(dataType, annotationType);
        }
        if (dataType != null) {
            return annotationTemplateRepository.findByDataType(dataType);
        }
        if (annotationType != null) {
            return annotationTemplateRepository.findByAnnotationType(annotationType);
        }
        return annotationTemplateRepository.findAll();
    }

    @Override
    public List<ProjectVO> getAdminProjects() {
        User currentUser = getCurrentUserEntity();
        List<Project> projects = projectRepository.findByAdminId(currentUser.getId());
        return projects.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void updateProjectProgress(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND));

        List<AnnotationTask> tasks = annotationTaskRepository.findByProjectId(projectId);
        int totalTaskCount = tasks.size();
        int completedTaskCount = 0;

        for (AnnotationTask task : tasks) {
            if (task.getStatus() == TaskStatusEnum.PASSED || task.getStatus() == TaskStatusEnum.COMPLETED) {
                completedTaskCount++;
            }
        }

        project.setTotalTaskCount(totalTaskCount);
        project.setCompletedTaskCount(completedTaskCount);

        if (totalTaskCount > 0 && completedTaskCount > 0 && project.getStatus() == ProjectStatusEnum.PUBLISHED) {
            project.setStatus(ProjectStatusEnum.IN_PROGRESS);
        }

        projectRepository.save(project);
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

    private ProjectVO convertToVO(Project project) {
        ProjectVO vo = new ProjectVO();
        BeanUtils.copyProperties(project, vo);

        if (project.getDataType() != null) {
            vo.setDataTypeDesc(project.getDataType().getDesc());
        }
        if (project.getAnnotationType() != null) {
            vo.setAnnotationTypeDesc(project.getAnnotationType().getDesc());
        }
        if (project.getStatus() != null) {
            vo.setStatusDesc(project.getStatus().getDesc());
        }

        if (project.getTotalTaskCount() != null && project.getTotalTaskCount() > 0) {
            int completed = project.getCompletedTaskCount() != null ? project.getCompletedTaskCount() : 0;
            vo.setProgress((completed * 100.0) / project.getTotalTaskCount());
        } else {
            vo.setProgress(0.0);
        }

        if (project.getClientId() != null) {
            userRepository.findById(project.getClientId()).ifPresent(user -> {
                vo.setClientName(user.getRealName() != null ? user.getRealName() : user.getUsername());
            });
        }

        if (project.getAdminId() != null) {
            userRepository.findById(project.getAdminId()).ifPresent(user -> {
                vo.setAdminName(user.getRealName() != null ? user.getRealName() : user.getUsername());
            });
        }

        if (project.getTemplateId() != null) {
            annotationTemplateRepository.findById(project.getTemplateId()).ifPresent(template -> {
                vo.setTemplateName(template.getName());
            });
        }

        List<AnnotationTask> tasks = annotationTaskRepository.findByProjectId(project.getId());
        double totalAccuracy = 0.0;
        int accuracyCount = 0;
        for (AnnotationTask task : tasks) {
            if (task.getStatus() == TaskStatusEnum.PASSED || task.getStatus() == TaskStatusEnum.COMPLETED) {
                List<AuditRecord> auditRecords = auditRecordRepository.findByTaskIdOrderByCreateTimeDesc(task.getId());
                if (!auditRecords.isEmpty() && auditRecords.get(0).getAccuracy() != null) {
                    totalAccuracy += auditRecords.get(0).getAccuracy();
                    accuracyCount++;
                }
            }
        }
        if (accuracyCount > 0) {
            vo.setAvgAccuracy(totalAccuracy / accuracyCount);
        }

        return vo;
    }
}
