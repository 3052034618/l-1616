package com.datalabel.service;

import com.datalabel.dto.AuditSubmitDTO;
import com.datalabel.dto.PageQueryDTO;
import com.datalabel.vo.AuditRecordVO;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Map;

public interface AuditService {

    Page<AuditRecordVO> listAuditRecords(PageQueryDTO dto, Long projectId);

    AuditRecordVO submitAudit(AuditSubmitDTO dto);

    List<AuditRecordVO> getMyAuditRecords();

    Map<String, Object> randomSampling(Long projectId, Integer sampleCount);

    Double calculateTaskAccuracy(Long taskId);

    Double calculateProjectAccuracy(Long projectId);
}
