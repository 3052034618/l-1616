package com.datalabel.entity;

import com.datalabel.enums.AnnotationTypeEnum;
import com.datalabel.enums.DataTypeEnum;
import com.datalabel.enums.ProjectStatusEnum;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "project")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 128)
    private String name;

    @Column(name = "description", length = 1024)
    private String description;

    @Column(name = "client_id", nullable = false)
    private Long clientId;

    @Column(name = "admin_id")
    private Long adminId;

    @Enumerated(EnumType.STRING)
    @Column(name = "data_type", nullable = false, length = 32)
    private DataTypeEnum dataType;

    @Enumerated(EnumType.STRING)
    @Column(name = "annotation_type", nullable = false, length = 32)
    private AnnotationTypeEnum annotationType;

    @Column(name = "specification", columnDefinition = "JSON")
    private String specification;

    @Column(name = "template_id")
    private Long templateId;

    @Column(name = "total_task_count", nullable = false)
    private Integer totalTaskCount = 0;

    @Column(name = "completed_task_count", nullable = false)
    private Integer completedTaskCount = 0;

    @Column(name = "accuracy_threshold", nullable = false)
    private Double accuracyThreshold = 0.9;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private ProjectStatusEnum status;

    @Column(name = "deadline")
    private LocalDateTime deadline;

    @CreationTimestamp
    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;

    @UpdateTimestamp
    @Column(name = "update_time", nullable = false)
    private LocalDateTime updateTime;
}
