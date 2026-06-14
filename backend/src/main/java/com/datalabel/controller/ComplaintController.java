package com.datalabel.controller;

import com.datalabel.common.Result;
import com.datalabel.dto.ComplaintCreateDTO;
import com.datalabel.dto.PageQueryDTO;
import com.datalabel.service.ComplaintService;
import com.datalabel.vo.ComplaintVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    @Autowired
    private ComplaintService complaintService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<ComplaintVO>> listComplaints(
            PageQueryDTO dto,
            @RequestParam(required = false) Integer status) {
        Page<ComplaintVO> page = complaintService.listComplaints(dto, status);
        return Result.success(page);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ANNOTATOR', 'AUDITOR')")
    public Result<ComplaintVO> createComplaint(@RequestBody ComplaintCreateDTO dto) {
        ComplaintVO vo = complaintService.createComplaint(dto);
        return Result.success(vo);
    }

    @PutMapping("/{id}/handle")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<ComplaintVO> handleComplaint(
            @PathVariable Long id,
            @RequestParam String handleResult,
            @RequestParam Boolean uphold) {
        ComplaintVO vo = complaintService.handleComplaint(id, handleResult, uphold);
        return Result.success(vo);
    }

    @GetMapping("/mine")
    @PreAuthorize("hasAnyRole('ANNOTATOR', 'AUDITOR')")
    public Result<List<ComplaintVO>> getMyComplaints() {
        List<ComplaintVO> list = complaintService.getMyComplaints();
        return Result.success(list);
    }
}
