package com.datalabel.repository;

import com.datalabel.entity.AuditRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditRecordRepository extends JpaRepository<AuditRecord, Long>, JpaSpecificationExecutor<AuditRecord> {

    List<AuditRecord> findByTaskId(Long taskId);

    List<AuditRecord> findByAuditorId(Long auditorId);

    List<AuditRecord> findByTaskIdOrderByCreateTimeDesc(Long taskId);
}
