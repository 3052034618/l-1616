package com.datalabel.controller;

import com.datalabel.common.Result;
import com.datalabel.dto.PageQueryDTO;
import com.datalabel.dto.ProjectCreateDTO;
import com.datalabel.dto.ProjectUpdateDTO;
import com.datalabel.entity.AnnotationTemplate;
import com.datalabel.enums.AnnotationTypeEnum;
import com.datalabel.enums.DataTypeEnum;
import com.datalabel.enums.RoleEnum;
import com.datalabel.service.ProjectService;
import com.datalabel.vo.ProjectVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    @GetMapping("/projects")
    public Result<Page<ProjectVO>> listProjects(PageQueryDTO dto) {
        Page<ProjectVO> page = projectService.listProjects(dto);
        return Result.success(page);
    }

    @GetMapping("/projects/{id}")
    public Result<ProjectVO> getProjectById(@PathVariable Long id) {
        ProjectVO projectVO = projectService.getProjectById(id);
        return Result.success(projectVO);
    }

    @PostMapping("/projects")
    @PreAuthorize("hasRole('CLIENT')")
    public Result<ProjectVO> createProject(@Validated @RequestBody ProjectCreateDTO dto) {
        ProjectVO projectVO = projectService.createProject(dto);
        return Result.success(projectVO);
    }

    @PutMapping("/projects/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public Result<ProjectVO> updateProject(@PathVariable Long id, @RequestBody ProjectUpdateDTO dto) {
        ProjectVO projectVO = projectService.updateProject(id, dto);
        return Result.success(projectVO);
    }

    @DeleteMapping("/projects/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public Result<Void> deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return Result.success();
    }

    @PostMapping("/projects/{id}/publish")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public Result<ProjectVO> publishProject(@PathVariable Long id) {
        ProjectVO projectVO = projectService.publishProject(id);
        return Result.success(projectVO);
    }

    @PostMapping("/projects/{id}/complete")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<ProjectVO> completeProject(@PathVariable Long id) {
        ProjectVO projectVO = projectService.completeProject(id);
        return Result.success(projectVO);
    }

    @GetMapping("/projects/mine")
    public Result<List<ProjectVO>> getMyProjects() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof com.datalabel.entity.User) {
            com.datalabel.entity.User user = (com.datalabel.entity.User) authentication.getPrincipal();
            if (user.getRole() == RoleEnum.ADMIN) {
                return Result.success(projectService.getAdminProjects());
            } else {
                return Result.success(projectService.getClientProjects());
            }
        }
        return Result.success(projectService.getClientProjects());
    }

    @GetMapping("/templates/recommend")
    public Result<List<AnnotationTemplate>> getRecommendTemplates(
            @RequestParam(required = false) DataTypeEnum dataType,
            @RequestParam(required = false) AnnotationTypeEnum annotationType) {
        List<AnnotationTemplate> templates = projectService.getRecommendTemplates(dataType, annotationType);
        return Result.success(templates);
    }
}
