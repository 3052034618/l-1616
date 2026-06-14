package com.datalabel.service;

import com.datalabel.enums.DataTypeEnum;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileService {

    String uploadFile(MultipartFile file, DataTypeEnum dataType);

    byte[] downloadFile(String filePath);

    String uploadMultipleFiles(List<MultipartFile> files, DataTypeEnum dataType, Long projectId);

    String generateDatasetDownloadUrl(Long projectId);
}
