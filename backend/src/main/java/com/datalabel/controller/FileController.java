package com.datalabel.controller;

import com.datalabel.common.Result;
import com.datalabel.enums.DataTypeEnum;
import com.datalabel.service.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api")
public class FileController {

    @Autowired
    private FileService fileService;

    @Value("${file.upload.path:./uploads}")
    private String uploadBasePath;

    @PostMapping("/files/upload")
    public Result<String> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) DataTypeEnum dataType) {
        String filePath = fileService.uploadFile(file, dataType);
        return Result.success(filePath);
    }

    @PostMapping("/files/batch-upload")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public Result<String> batchUploadFiles(
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam(required = false) DataTypeEnum dataType,
            @RequestParam Long projectId) {
        String result = fileService.uploadMultipleFiles(files, dataType, projectId);
        return Result.success(result);
    }

    @GetMapping("/projects/{projectId}/dataset/download")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<byte[]> downloadDataset(@PathVariable Long projectId) {
        String url = fileService.generateDatasetDownloadUrl(projectId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=project_" + projectId + "_dataset.json")
                .contentType(MediaType.APPLICATION_JSON)
                .body(("{\"downloadUrl\":\"" + url + "\"}").getBytes(StandardCharsets.UTF_8));
    }

    @GetMapping("/projects/{projectId}/dataset/export")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<byte[]> exportDataset(
            @PathVariable Long projectId,
            @RequestParam String file,
            @RequestParam String date) {
        String filePath = Paths.get(uploadBasePath, "exports", date, file).toString();
        byte[] data = fileService.downloadFile(filePath);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + file + "\"")
                .contentType(MediaType.APPLICATION_JSON)
                .body(data);
    }
}
