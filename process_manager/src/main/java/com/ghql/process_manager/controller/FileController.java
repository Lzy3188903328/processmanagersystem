package com.ghql.process_manager.controller;

import com.ghql.process_manager.common.PageResult;
import com.ghql.process_manager.common.Result;
import com.ghql.process_manager.dto.ArchiveRequest;
import com.ghql.process_manager.entity.FileInfo;
import com.ghql.process_manager.service.FileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @PostMapping("/upload")
    public Result<FileInfo> upload(@RequestParam("file") MultipartFile file,
                                    @RequestParam("departmentId") Long departmentId,
                                    @RequestParam(value = "directoryId", required = false) Long directoryId) {
        return Result.success("上传成功", fileService.upload(file, departmentId, directoryId));
    }

    @GetMapping
    public Result<PageResult<FileInfo>> listFiles(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long size,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String fileType,
            @RequestParam(required = false) Long uploaderId,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) Integer archived,
            @RequestParam(required = false) Long directoryId) {
        return Result.success(fileService.listFiles(page, size, departmentId, keyword,
                fileType, uploaderId, startTime, endTime, archived, directoryId));
    }

    @GetMapping("/{id}")
    public Result<FileInfo> getById(@PathVariable Long id) {
        return Result.success(fileService.getById(id));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        FileInfo fileInfo = fileService.getById(id);
        Resource resource = fileService.download(id);
        String encodedName = URLEncoder.encode(fileInfo.getOriginalName(), StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + encodedName + "\"; filename*=UTF-8''" + encodedName)
                .body(resource);
    }

    @GetMapping("/{id}/preview")
    public ResponseEntity<Resource> preview(@PathVariable Long id) {
        FileInfo fileInfo = fileService.getById(id);
        Resource resource = fileService.preview(id);
        MediaType mediaType = fileService.getMediaType(fileInfo);
        String encodedName = URLEncoder.encode(fileInfo.getOriginalName(), StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + encodedName + "\"; filename*=UTF-8''" + encodedName)
                .header(HttpHeaders.CACHE_CONTROL, "no-cache")
                .body(resource);
    }

    @PutMapping("/{id}/archive")
    public Result<Void> archive(@PathVariable Long id, @Valid @RequestBody(required = false) ArchiveRequest request) {
        fileService.archive(id, request);
        return Result.success("归档成功", null);
    }

    @PutMapping("/{id}/unarchive")
    public Result<Void> unarchive(@PathVariable Long id) {
        fileService.unarchive(id);
        return Result.success("取消归档成功", null);
    }

    @PutMapping("/{id}/move")
    public Result<Void> move(@PathVariable Long id, @RequestParam(required = false) Long directoryId) {
        fileService.moveToDirectory(id, directoryId);
        return Result.success("移动成功", null);
    }

    @PutMapping("/{id}/rename")
    public Result<Void> rename(@PathVariable Long id, @RequestBody java.util.Map<String, String> body) {
        fileService.rename(id, body.get("originalName"));
        return Result.success("重命名成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        fileService.delete(id);
        return Result.success("删除成功", null);
    }

    @PostMapping("/batch-delete")
    public Result<Void> batchDelete(@RequestBody java.util.List<Long> ids) {
        for (Long id : ids) {
            fileService.delete(id);
        }
        return Result.success("批量删除成功", null);
    }

    @PutMapping("/batch-archive")
    public Result<Void> batchArchive(@RequestBody java.util.List<Long> ids) {
        for (Long id : ids) {
            fileService.archive(id, null);
        }
        return Result.success("批量归档成功", null);
    }
}
