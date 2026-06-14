package com.datalabel.entity;

import com.datalabel.enums.AuditResultEnum;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "audit_record")
public class AuditRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "task_id", nullable = false)
    private Long taskId;

    @Column(name = "auditor_id", nullable = false)
    private Long auditorId;

    @Enumerated(EnumType.STRING)
    @Column(name = "result", nullable = false, length = 32)
    private AuditResultEnum result;

    @Column(name = "accuracy")
    private Double accuracy;

    @Column(name = "comment", length = 1024)
    private String comment;

    @Column(name = "defect_details", columnDefinition = "JSON")
    private String defectDetails;

    @CreationTimestamp
    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;
}
