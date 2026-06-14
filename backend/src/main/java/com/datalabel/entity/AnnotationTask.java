package com.datalabel.entity;

import com.datalabel.enums.TaskStatusEnum;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "annotation_task")
public class AnnotationTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "project_id", nullable = false)
    private Long projectId;

    @Column(name = "data_url", nullable = false, length = 1024)
    private String dataUrl;

    @Column(name = "data_name", length = 256)
    private String dataName;

    @Column(name = "metadata", columnDefinition = "JSON")
    private String metadata;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private TaskStatusEnum status;

    @Column(name = "annotator_id")
    private Long annotatorId;

    @Column(name = "assigned_time")
    private LocalDateTime assignedTime;

    @Column(name = "submit_time")
    private LocalDateTime submitTime;

    @Column(name = "audit_time")
    private LocalDateTime auditTime;

    @Column(name = "auditor_id")
    private Long auditorId;

    @Column(name = "retry_count", nullable = false)
    private Integer retryCount = 0;

    @CreationTimestamp
    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;

    @UpdateTimestamp
    @Column(name = "update_time", nullable = false)
    private LocalDateTime updateTime;
}
