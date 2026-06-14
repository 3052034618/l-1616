package com.datalabel.entity;

import lombok.Data;

import javax.persistence.*;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "operation_statistics")
public class OperationStatistics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "statistics_date", nullable = false)
    private LocalDate statisticsDate;

    @Column(name = "project_id", nullable = false)
    private Long projectId;

    @Column(name = "total_annotation_count", nullable = false)
    private Integer totalAnnotationCount = 0;

    @Column(name = "passed_count", nullable = false)
    private Integer passedCount = 0;

    @Column(name = "rejected_count", nullable = false)
    private Integer rejectedCount = 0;

    @Column(name = "avg_accuracy")
    private Double avgAccuracy = 0.0;

    @Column(name = "avg_duration")
    private Double avgDuration = 0.0;

    @Column(name = "on_time_delivery_rate")
    private Double onTimeDeliveryRate = 0.0;
}
