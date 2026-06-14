package com.datalabel.controller;

import com.datalabel.common.Result;
import com.datalabel.dto.AnnotationSubmitDTO;
import com.datalabel.dto.PageQueryDTO;
import com.datalabel.dto.TaskAssignDTO;
import com.datalabel.enums.TaskStatusEnum;
import com.datalabel.service.TaskService;
import com.datalabel.vo.AnnotationTaskVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'AUDITOR')")
    public Result<Page<AnnotationTaskVO>> listTasks(
            PageQueryDTO dto,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) TaskStatusEnum status) {
        Page<AnnotationTaskVO> page = taskService.listTasks(dto, projectId, status);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AUDITOR', 'ANNOTATOR')")
    public Result<AnnotationTaskVO> getTaskById(@PathVariable Long id) {
        AnnotationTaskVO taskVO = taskService.getTaskById(id);
        return Result.success(taskVO);
    }

    @PostMapping("/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String, Object>> assignTasks(@RequestBody TaskAssignDTO dto) {
        Map<String, Object> result = taskService.assignTasks(dto);
        return Result.success(result);
    }

    @PostMapping("/smart-assign")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<Map<String, Object>>> smartAssignTasks(
            @RequestParam Long projectId,
            @RequestParam(required = false) Integer count) {
        List<Map<String, Object>> result = taskService.smartAssignTasks(projectId, count);
        return Result.success(result);
    }

    @PostMapping("/{id}/claim")
    @PreAuthorize("hasRole('ANNOTATOR')")
    public Result<AnnotationTaskVO> claimTask(@PathVariable Long id) {
        AnnotationTaskVO taskVO = taskService.claimTask(id);
        return Result.success(taskVO);
    }

    @PostMapping("/submit")
    @PreAuthorize("hasRole('ANNOTATOR')")
    public Result<AnnotationTaskVO> submitAnnotation(@Validated @RequestBody AnnotationSubmitDTO dto) {
        AnnotationTaskVO taskVO = taskService.submitAnnotation(dto);
        return Result.success(taskVO);
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('ANNOTATOR')")
    public Result<List<AnnotationTaskVO>> getMyTasks(@RequestParam(required = false) TaskStatusEnum status) {
        List<AnnotationTaskVO> tasks = taskService.getMyTasks(status);
        return Result.success(tasks);
    }

    @GetMapping("/audit")
    @PreAuthorize("hasAnyRole('AUDITOR', 'ADMIN')")
    public Result<List<AnnotationTaskVO>> getAuditTasks(@RequestParam(required = false) TaskStatusEnum status) {
        List<AnnotationTaskVO> tasks = taskService.getAuditTasks(status);
        return Result.success(tasks);
    }
}
