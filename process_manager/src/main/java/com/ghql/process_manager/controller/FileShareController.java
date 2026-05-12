package com.ghql.process_manager.controller;

import com.ghql.process_manager.common.Result;
import com.ghql.process_manager.entity.FileInfo;
import com.ghql.process_manager.entity.FileShare;
import com.ghql.process_manager.service.FileShareService;
import com.ghql.process_manager.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
@RequestMapping("/api/share")
@RequiredArgsConstructor
public class FileShareController {

    private final FileShareService fileShareService;
    private final FileService fileService;

    @PostMapping
    public Result<FileShare> createShare(@RequestBody Map<String, Object> body) {
        Long fileId = Long.valueOf(body.get("fileId").toString());
        String password = (String) body.get("password");
        Integer expireMinutes = body.get("expireMinutes") != null ? Integer.valueOf(body.get("expireMinutes").toString()) : null;
        Integer maxDownloads = body.get("maxDownloads") != null ? Integer.valueOf(body.get("maxDownloads").toString()) : null;
        return Result.success("创建分享链接成功", fileShareService.createShare(fileId, password, expireMinutes, maxDownloads));
    }

    @GetMapping("/{token}")
    public Result<FileInfo> getShareInfo(@PathVariable String token) {
        return Result.success(fileShareService.getShareFileInfo(token));
    }

    @GetMapping("/{token}/download")
    public ResponseEntity<Resource> downloadByShareToken(
            @PathVariable String token,
            @RequestParam(required = false) String password) {
        FileInfo fileInfo = fileShareService.getShareFileInfo(token);
        Resource resource = fileShareService.downloadByShareToken(token, password);
        String encodedName = URLEncoder.encode(fileInfo.getOriginalName(), StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + encodedName + "\"; filename*=UTF-8''" + encodedName)
                .body(resource);
    }
}
