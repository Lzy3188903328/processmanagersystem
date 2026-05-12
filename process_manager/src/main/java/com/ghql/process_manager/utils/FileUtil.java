package com.ghql.process_manager.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Component
public class FileUtil {

    @Value("${file.upload-path}")
    private String uploadPath;

    private static final java.util.Set<String> ALLOWED_EXTENSIONS = java.util.Set.of(
            "doc", "docx", "xls", "xlsx", "pdf", "png", "jpg", "jpeg", "gif", "zip", "rar", "ppt", "pptx", "txt", "csv"
    );

    private static final java.util.Set<String> FORBIDDEN_EXTENSIONS = java.util.Set.of(
            "exe", "bat", "sh", "cmd", "com", "vbs", "js", "ps1"
    );

    @jakarta.annotation.PostConstruct
    public void init() {
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        System.out.println("文件上传目录: " + dir.getAbsolutePath());
    }

    public String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
    }

    public void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new com.ghql.process_manager.common.BusinessException("上传文件不能为空");
        }
        if (file.getSize() > 100 * 1024 * 1024) {
            throw new com.ghql.process_manager.common.BusinessException("文件大小不能超过100MB");
        }
        String ext = getFileExtension(file.getOriginalFilename());
        if (FORBIDDEN_EXTENSIONS.contains(ext)) {
            throw new com.ghql.process_manager.common.BusinessException("禁止上传危险文件类型: " + ext);
        }
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new com.ghql.process_manager.common.BusinessException("不支持的文件类型: " + ext);
        }
    }

    public String generateStoragePath(Long departmentId, String originalFilename) {
        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String ext = getFileExtension(originalFilename);
        String storageName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        return String.format("department/%d/%s/%s", departmentId, dateDir, storageName);
    }

    public String saveFile(MultipartFile file, String relativePath) throws IOException {
        Path fullPath = Paths.get(uploadPath, relativePath).toAbsolutePath();
        Files.createDirectories(fullPath.getParent());
        file.transferTo(fullPath.toFile());
        return fullPath.toString();
    }

    public void deleteFile(String filePath) {
        if (filePath != null) {
            File file = new File(filePath);
            if (file.exists()) {
                file.delete();
            }
        }
    }

    public String copyFile(Long targetDepartmentId, String sourceFilePath, String originalFilename) throws IOException {
        Path sourcePath = Paths.get(sourceFilePath);
        if (!Files.exists(sourcePath)) {
            throw new IOException("源文件不存在");
        }
        String relativePath = generateStoragePath(targetDepartmentId, originalFilename);
        Path targetPath = Paths.get(uploadPath, relativePath).toAbsolutePath();
        Files.createDirectories(targetPath.getParent());
        Files.copy(sourcePath, targetPath);
        return targetPath.toString();
    }

    public String getUploadBasePath() {
        return uploadPath;
    }

    public Path getFilePath(String filePath) {
        return Paths.get(filePath);
    }
}
