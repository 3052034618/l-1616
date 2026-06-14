package com.datalabel.service;

import com.datalabel.dto.PageQueryDTO;
import com.datalabel.dto.ProjectCreateDTO;
import com.datalabel.dto.ProjectUpdateDTO;
import com.datalabel.entity.AnnotationTemplate;
import com.datalabel.enums.AnnotationTypeEnum;
import com.datalabel.enums.DataTypeEnum;
import com.datalabel.vo.ProjectVO;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ProjectService {

    Page<ProjectVO> listProjects(PageQueryDTO dto);

    ProjectVO getProjectById(Long id);

    ProjectVO createProject(ProjectCreateDTO dto);

    ProjectVO updateProject(Long id, ProjectUpdateDTO dto);

    void deleteProject(Long id);

    ProjectVO publishProject(Long id);

    ProjectVO completeProject(Long id);

    List<ProjectVO> getClientProjects();

    List<AnnotationTemplate> getRecommendTemplates(DataTypeEnum dataType, AnnotationTypeEnum annotationType);

    List<ProjectVO> getAdminProjects();

    void updateProjectProgress(Long projectId);
}
