package com.datalabel.service.impl;

import com.datalabel.common.ResultCode;
import com.datalabel.entity.AnnotationResult;
import com.datalabel.entity.AnnotationTask;
import com.datalabel.entity.AuditRecord;
import com.datalabel.entity.Project;
import com.datalabel.entity.User;
import com.datalabel.enums.DataTypeEnum;
import com.datalabel.enums.RoleEnum;
import com.datalabel.enums.TaskStatusEnum;
import com.datalabel.exception.BusinessException;
import com.datalabel.repository.AnnotationResultRepository;
import com.datalabel.repository.AnnotationTaskRepository;
import com.datalabel.repository.AuditRecordRepository;
import com.datalabel.repository.ProjectRepository;
import com.datalabel.repository.UserRepository;
import com.datalabel.service.FileService;
import com.datalabel.service.ProjectService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private AnnotationTaskRepository annotationTaskRepository;

    @Autowired
    private AnnotationResultRepository annotationResultRepository;

    @Autowired
    private AuditRecordRepository auditRecordRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectService projectService;

    @Value("${file.upload.path:./uploads}")
    private String uploadBasePath;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String uploadFile(MultipartFile file, DataTypeEnum dataType) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.FILE_UPLOAD_ERROR);
        }

        return saveFile(file, dataType);
    }

    @Override
    public byte[] downloadFile(String filePath) {
        if (!StringUtils.hasText(filePath)) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }

        try {
            Path path = Paths.get(filePath);
            if (!Files.exists(path)) {
                path = Paths.get(uploadBasePath, filePath);
            }
            if (!Files.exists(path)) {
                throw new BusinessException(ResultCode.NOT_FOUND);
            }
            return Files.readAllBytes(path);
        } catch (IOException e) {
            throw new BusinessException(ResultCode.FAIL.getCode(), "文件读取失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public String uploadMultipleFiles(List<MultipartFile> files, DataTypeEnum dataType, Long projectId) {
        if (files == null || files.isEmpty()) {
            throw new BusinessException(ResultCode.FILE_UPLOAD_ERROR);
        }

        User currentUser = getCurrentUserEntity();
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND));

        if (currentUser.getRole() == RoleEnum.CLIENT && !project.getClientId().equals(currentUser.getId())) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        int successCount = 0;
        List<String> errorMessages = new ArrayList<>();

        for (MultipartFile file : files) {
            if (file.isEmpty()) {
                continue;
            }
            try {
                String savedPath = saveFile(file, dataType);
                AnnotationTask task = new AnnotationTask();
                task.setProjectId(projectId);
                task.setDataUrl(savedPath);
                task.setDataName(file.getOriginalFilename());
                task.setStatus(TaskStatusEnum.PENDING);
                task.setRetryCount(0);
                annotationTaskRepository.save(task);
                successCount++;
            } catch (Exception e) {
                errorMessages.add(file.getOriginalFilename() + ": " + e.getMessage());
            }
        }

        projectService.updateProjectProgress(projectId);

        if (successCount == 0) {
            throw new BusinessException(ResultCode.FILE_UPLOAD_ERROR);
        }

        return "成功上传 " + successCount + " 个文件" +
                (errorMessages.isEmpty() ? "" : "，失败: " + String.join("; ", errorMessages));
    }

    @Override
    public String generateDatasetDownloadUrl(Long projectId) {
        User currentUser = getCurrentUserEntity();
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND));

        if (currentUser.getRole() == RoleEnum.CLIENT && !project.getClientId().equals(currentUser.getId())) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        try {
            List<AnnotationTask> tasks = annotationTaskRepository.findByProjectId(projectId);
            ArrayNode datasetArray = objectMapper.createArrayNode();

            for (AnnotationTask task : tasks) {
                if (task.getStatus() == TaskStatusEnum.PASSED || task.getStatus() == TaskStatusEnum.COMPLETED) {
                    ObjectNode taskNode = objectMapper.createObjectNode();
                    taskNode.put("taskId", task.getId());
                    taskNode.put("dataUrl", task.getDataUrl());
                    taskNode.put("dataName", task.getDataName());
                    taskNode.put("status", task.getStatus().name());

                    AnnotationResult result = annotationResultRepository
                            .findTopByTaskIdOrderByCreateTimeDesc(task.getId())
                            .orElse(null);
                    if (result != null) {
                        taskNode.set("annotationData", objectMapper.readTree(result.getAnnotationData()));
                        taskNode.put("annotatorId", result.getAnnotatorId());
                        taskNode.put("annotationDuration", result.getAnnotationDuration());

                        userRepository.findById(result.getAnnotatorId()).ifPresent(user -> {
                            taskNode.put("annotatorName",
                                    user.getRealName() != null ? user.getRealName() : user.getUsername());
                        });
                    }

                    List<AuditRecord> auditRecords = auditRecordRepository.findByTaskIdOrderByCreateTimeDesc(task.getId());
                    if (!auditRecords.isEmpty()) {
                        AuditRecord audit = auditRecords.get(0);
                        taskNode.put("auditResult", audit.getResult().name());
                        taskNode.put("accuracy", audit.getAccuracy());
                        taskNode.put("auditComment", audit.getComment());
                    }

                    datasetArray.add(taskNode);
                }
            }

            String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            String exportDir = Paths.get(uploadBasePath, "exports", dateStr).toString();
            File dir = new File(exportDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String fileName = "project_" + projectId + "_dataset_" + UUID.randomUUID().toString().substring(0, 8) + ".json";
            Path filePath = Paths.get(exportDir, fileName);
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(filePath.toFile(), datasetArray);

            return "/api/projects/" + projectId + "/dataset/export?file=" + fileName + "&date=" + dateStr;
        } catch (IOException e) {
            throw new BusinessException(ResultCode.FAIL.getCode(), "数据集导出失败: " + e.getMessage());
        }
    }

    private String saveFile(MultipartFile file, DataTypeEnum dataType) {
        try {
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            String typeFolder = dataType != null ? dataType.name().toLowerCase() : "other";
            String saveDir = Paths.get(uploadBasePath, typeFolder, dateStr).toString();

            File dir = new File(saveDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String newFileName = UUID.randomUUID().toString().replace("-", "") + extension;
            Path filePath = Paths.get(saveDir, newFileName);
            file.transferTo(filePath.toFile());

            return Paths.get(typeFolder, dateStr, newFileName).toString();
        } catch (IOException e) {
            throw new BusinessException(ResultCode.FILE_UPLOAD_ERROR);
        }
    }

    private User getCurrentUserEntity() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof User)) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        User principal = (User) authentication.getPrincipal();
        return userRepository.findById(principal.getId())
                .orElseThrow(() -> new BusinessException(ResultCode.USER_NOT_FOUND));
    }
}
