package com.datalabel.repository;

import com.datalabel.entity.AnnotationResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AnnotationResultRepository extends JpaRepository<AnnotationResult, Long>, JpaSpecificationExecutor<AnnotationResult> {

    List<AnnotationResult> findByTaskId(Long taskId);

    List<AnnotationResult> findByAnnotatorId(Long annotatorId);

    Optional<AnnotationResult> findTopByTaskIdOrderByCreateTimeDesc(Long taskId);
}
