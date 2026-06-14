package com.datalabel.repository;

import com.datalabel.entity.AnnotationTemplate;
import com.datalabel.enums.AnnotationTypeEnum;
import com.datalabel.enums.DataTypeEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnnotationTemplateRepository extends JpaRepository<AnnotationTemplate, Long>, JpaSpecificationExecutor<AnnotationTemplate> {

    List<AnnotationTemplate> findByDataType(DataTypeEnum dataType);

    List<AnnotationTemplate> findByAnnotationType(AnnotationTypeEnum annotationType);

    List<AnnotationTemplate> findByDataTypeAndAnnotationType(DataTypeEnum dataType, AnnotationTypeEnum annotationType);
}
