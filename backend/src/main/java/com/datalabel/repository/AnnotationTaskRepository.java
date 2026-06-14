package com.datalabel.repository;

import com.datalabel.entity.AnnotationTask;
import com.datalabel.enums.TaskStatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnnotationTaskRepository extends JpaRepository<AnnotationTask, Long>, JpaSpecificationExecutor<AnnotationTask> {

    List<AnnotationTask> findByProjectId(Long projectId);

    List<AnnotationTask> findByAnnotatorId(Long annotatorId);

    List<AnnotationTask> findByAuditorId(Long auditorId);

    List<AnnotationTask> findByProjectIdAndStatus(Long projectId, TaskStatusEnum status);

    List<AnnotationTask> findByAnnotatorIdAndStatus(Long annotatorId, TaskStatusEnum status);

    List<AnnotationTask> findByAuditorIdAndStatus(Long auditorId, TaskStatusEnum status);

    long countByProjectIdAndStatus(Long projectId, TaskStatusEnum status);

    long countByAnnotatorIdAndStatusIn(Long annotatorId, List<TaskStatusEnum> statuses);
}
