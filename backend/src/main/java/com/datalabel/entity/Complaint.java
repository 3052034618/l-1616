package com.datalabel.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "complaint")
public class Complaint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "project_id", nullable = false)
    private Long projectId;

    @Column(name = "task_id", nullable = false)
    private Long taskId;

    @Column(name = "complainant_id", nullable = false)
    private Long complainantId;

    @Column(name = "respondent_id", nullable = false)
    private Long respondentId;

    @Column(name = "reason", nullable = false, length = 1024)
    private String reason;

    @Column(name = "status", nullable = false)
    private Integer status = 0;

    @Column(name = "handler_id")
    private Long handlerId;

    @Column(name = "handle_result", length = 1024)
    private String handleResult;

    @CreationTimestamp
    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;

    @Column(name = "handle_time")
    private LocalDateTime handleTime;
}
