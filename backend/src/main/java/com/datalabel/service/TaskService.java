package com.datalabel.service;

import com.datalabel.dto.AnnotationSubmitDTO;
import com.datalabel.dto.PageQueryDTO;
import com.datalabel.dto.TaskAssignDTO;
import com.datalabel.enums.TaskStatusEnum;
import com.datalabel.vo.AnnotationTaskVO;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Map;

public interface TaskService {

    Page<AnnotationTaskVO> listTasks(PageQueryDTO dto, Long projectId, TaskStatusEnum status);

    AnnotationTaskVO getTaskById(Long id);

    Map<String, Object> assignTasks(TaskAssignDTO dto);

    List<Map<String, Object>> smartAssignTasks(Long projectId, Integer count);

    AnnotationTaskVO claimTask(Long taskId);

    AnnotationTaskVO submitAnnotation(AnnotationSubmitDTO dto);

    List<AnnotationTaskVO> getMyTasks(TaskStatusEnum status);

    List<AnnotationTaskVO> getAuditTasks(TaskStatusEnum status);

    void updateTaskStatus(Long taskId, TaskStatusEnum status);
}
