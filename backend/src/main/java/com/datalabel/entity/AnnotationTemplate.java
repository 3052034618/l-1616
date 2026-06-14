package com.datalabel.entity;

import com.datalabel.enums.AnnotationTypeEnum;
import com.datalabel.enums.DataTypeEnum;
import lombok.Data;

import javax.persistence.*;

@Data
@Entity
@Table(name = "annotation_template")
public class AnnotationTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 128)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "data_type", nullable = false, length = 32)
    private DataTypeEnum dataType;

    @Enumerated(EnumType.STRING)
    @Column(name = "annotation_type", nullable = false, length = 32)
    private AnnotationTypeEnum annotationType;

    @Column(name = "config", columnDefinition = "JSON", nullable = false)
    private String config;

    @Column(name = "description", length = 1024)
    private String description;
}
