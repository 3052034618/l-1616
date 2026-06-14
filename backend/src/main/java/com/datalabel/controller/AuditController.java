package com.datalabel.controller;

import com.datalabel.common.Result;
import com.datalabel.dto.AuditSubmitDTO;
import com.datalabel.dto.PageQueryDTO;
import com.datalabel.service.AuditService;
import com.datalabel.vo.AuditRecordVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuditController {

    @Autowired
    private AuditService auditService;

    @GetMapping("/audits")
    @PreAuthorize("hasAnyRole('ADMIN', 'AUDITOR')")
    public Result<Page<AuditRecordVO>> listAuditRecords(
            PageQueryDTO dto,
            @RequestParam(required = false) Long projectId) {
        Page<AuditRecordVO> page = auditService.listAuditRecords(dto, projectId);
        return Result.success(page);
    }

    @PostMapping("/audits")
    @PreAuthorize("hasRole('AUDITOR')")
    public Result<AuditRecordVO> submitAudit(@Validated @RequestBody AuditSubmitDTO dto) {
        AuditRecordVO vo = auditService.submitAudit(dto);
        return Result.success(vo);
    }

    @GetMapping("/audits/mine")
    @PreAuthorize("hasRole('AUDITOR')")
    public Result<List<AuditRecordVO>> getMyAuditRecords() {
        List<AuditRecordVO> list = auditService.getMyAuditRecords();
        return Result.success(list);
    }

    @PostMapping("/projects/{projectId}/sampling")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String, Object>> randomSampling(
            @PathVariable Long projectId,
            @RequestParam Integer sampleCount) {
        Map<String, Object> result = auditService.randomSampling(projectId, sampleCount);
        return Result.success(result);
    }

    @GetMapping("/projects/{projectId}/accuracy")
    @PreAuthorize("hasAnyRole('ADMIN', 'AUDITOR', 'CLIENT')")
    public Result<Double> getProjectAccuracy(@PathVariable Long projectId) {
        Double accuracy = auditService.calculateProjectAccuracy(projectId);
        return Result.success(accuracy);
    }
}
