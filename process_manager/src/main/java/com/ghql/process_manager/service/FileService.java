package com.ghql.process_manager.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ghql.process_manager.common.BusinessException;
import com.ghql.process_manager.common.PageResult;
import com.ghql.process_manager.dto.ArchiveRequest;
import com.ghql.process_manager.entity.Department;
import com.ghql.process_manager.entity.FileInfo;
import com.ghql.process_manager.entity.User;
import com.ghql.process_manager.mapper.DepartmentMapper;
import com.ghql.process_manager.mapper.FileInfoMapper;
import com.ghql.process_manager.mapper.FileTransferMapper;
import com.ghql.process_manager.utils.FileUtil;
import com.ghql.process_manager.utils.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FileService {

    private final FileInfoMapper fileInfoMapper;
    private final DepartmentMapper departmentMapper;
    private final FileTransferMapper fileTransferMapper;
    private final SecurityUtil securityUtil;
    private final FileUtil fileUtil;

    @Transactional
    @com.ghql.process_manager.common.OperLog("文件上传")
    public FileInfo upload(MultipartFile file, Long departmentId, Long directoryId) {
        User currentUser = securityUtil.getCurrentUser();
        if (currentUser == null) {
            throw new BusinessException("未登录");
        }

        if (!"BOSS".equals(currentUser.getRole())) {
            if (!currentUser.getDepartmentId().equals(departmentId)) {
                throw new BusinessException("只能上传文件到自己部门工作区");
            }
        }

        fileUtil.validateFile(file);

        String relativePath = fileUtil.generateStoragePath(departmentId, file.getOriginalFilename());
        try {
            String absolutePath = fileUtil.saveFile(file, relativePath);
            FileInfo fileInfo = new FileInfo();
            fileInfo.setOriginalName(file.getOriginalFilename());
            fileInfo.setStorageName(relativePath.substring(relativePath.lastIndexOf("/") + 1));
            fileInfo.setFileSize(file.getSize());
            fileInfo.setFileType(fileUtil.getFileExtension(file.getOriginalFilename()));
            fileInfo.setFilePath(absolutePath);
            fileInfo.setDepartmentId(departmentId);
            fileInfo.setDirectoryId(directoryId);
            fileInfo.setUploaderId(currentUser.getId());
            fileInfo.setUploaderName(currentUser.getRealName());
            fileInfo.setArchived(0);
            fileInfoMapper.insert(fileInfo);
            return fileInfo;
        } catch (Exception e) {
            throw new BusinessException("文件上传失败: " + e.getMessage());
        }
    }

    public PageResult<FileInfo> listFiles(long page, long size, Long departmentId, String keyword,
                                            String fileType, Long uploaderId, String startTime,
                                            String endTime, Integer archived, Long directoryId) {
        User currentUser = securityUtil.getCurrentUser();
        LambdaQueryWrapper<FileInfo> wrapper = new LambdaQueryWrapper<>();

        if ("BOSS".equals(currentUser.getRole())) {
            if (departmentId != null) {
                wrapper.eq(FileInfo::getDepartmentId, departmentId);
            }
        } else {
            wrapper.eq(FileInfo::getDepartmentId, currentUser.getDepartmentId());
        }

        if (directoryId != null) {
            wrapper.eq(FileInfo::getDirectoryId, directoryId);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(FileInfo::getOriginalName, keyword);
        }
        if (fileType != null && !fileType.isEmpty()) {
            wrapper.eq(FileInfo::getFileType, fileType);
        }
        if (uploaderId != null) {
            wrapper.eq(FileInfo::getUploaderId, uploaderId);
        }
        if (startTime != null && !startTime.isEmpty()) {
            wrapper.ge(FileInfo::getCreateTime, startTime);
        }
        if (endTime != null && !endTime.isEmpty()) {
            wrapper.le(FileInfo::getCreateTime, endTime + " 23:59:59");
        }
        if (archived != null) {
            wrapper.eq(FileInfo::getArchived, archived);
        } else {
            wrapper.eq(FileInfo::getArchived, 0);
        }

        wrapper.orderByDesc(FileInfo::getCreateTime);
        Page<FileInfo> result = fileInfoMapper.selectPage(new Page<>(page, size), wrapper);
        return new PageResult<>(result.getRecords(), result.getTotal(), page, size);
    }

    public FileInfo getById(Long id) {
        FileInfo fileInfo = fileInfoMapper.selectById(id);
        if (fileInfo == null) {
            return null;
        }
        User currentUser = securityUtil.getCurrentUser();
        if (!checkFileAccess(currentUser, fileInfo)) {
            throw new BusinessException("无权查看该文件信息");
        }
        return fileInfo;
    }

    public Resource download(Long id) {
        User currentUser = securityUtil.getCurrentUser();
        FileInfo fileInfo = fileInfoMapper.selectById(id);
        if (fileInfo == null) {
            throw new BusinessException("文件不存在");
        }

        boolean hasAccess = checkFileAccess(currentUser, fileInfo);

        if (!hasAccess) {
            throw new BusinessException("无权下载该文件");
        }

        return loadFileResource(fileInfo);
    }

    public Resource preview(Long id) {
        User currentUser = securityUtil.getCurrentUser();
        FileInfo fileInfo = fileInfoMapper.selectById(id);
        if (fileInfo == null) {
            throw new BusinessException("文件不存在");
        }

        boolean hasAccess = checkFileAccess(currentUser, fileInfo);

        if (!hasAccess) {
            throw new BusinessException("无权预览该文件");
        }

        return loadFileResource(fileInfo);
    }

    private boolean checkFileAccess(User currentUser, FileInfo fileInfo) {
        boolean isBoss = "BOSS".equals(currentUser.getRole());
        boolean isSameDepartment = currentUser.getDepartmentId() != null
                && currentUser.getDepartmentId().equals(fileInfo.getDepartmentId());
        boolean isReceiver = fileTransferMapper.selectCount(
                new LambdaQueryWrapper<com.ghql.process_manager.entity.FileTransfer>()
                        .eq(com.ghql.process_manager.entity.FileTransfer::getFileId, fileInfo.getId())
                        .eq(com.ghql.process_manager.entity.FileTransfer::getReceiverId, currentUser.getId())
                        .eq(com.ghql.process_manager.entity.FileTransfer::getStatus, "RECEIVED")
        ) > 0;
        return isBoss || isSameDepartment || isReceiver;
    }

    Resource loadFileResource(FileInfo fileInfo) {
        try {
            Path filePath = Paths.get(fileInfo.getFilePath());
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists()) {
                throw new BusinessException("文件已丢失");
            }
            return resource;
        } catch (MalformedURLException e) {
            throw new BusinessException("文件路径错误");
        }
    }

    public org.springframework.http.MediaType getMediaType(FileInfo fileInfo) {
        String ext = fileInfo.getFileType();
        if (ext == null) return org.springframework.http.MediaType.APPLICATION_OCTET_STREAM;
        return switch (ext.toLowerCase()) {
            case "jpg", "jpeg" -> org.springframework.http.MediaType.IMAGE_JPEG;
            case "png" -> org.springframework.http.MediaType.IMAGE_PNG;
            case "gif" -> org.springframework.http.MediaType.IMAGE_GIF;
            case "pdf" -> org.springframework.http.MediaType.APPLICATION_PDF;
            case "txt", "csv" -> org.springframework.http.MediaType.parseMediaType("text/plain;charset=UTF-8");
            case "html" -> org.springframework.http.MediaType.TEXT_HTML;
            case "xml" -> org.springframework.http.MediaType.APPLICATION_XML;
            case "json" -> org.springframework.http.MediaType.APPLICATION_JSON;
            default -> org.springframework.http.MediaType.APPLICATION_OCTET_STREAM;
        };
    }

    public void archive(Long id, ArchiveRequest request) {
        User currentUser = securityUtil.getCurrentUser();
        FileInfo fileInfo = fileInfoMapper.selectById(id);
        if (fileInfo == null) {
            throw new BusinessException("文件不存在");
        }

        if (!"BOSS".equals(currentUser.getRole()) && !currentUser.getDepartmentId().equals(fileInfo.getDepartmentId())) {
            throw new BusinessException("无权归档该文件");
        }

        fileInfo.setArchived(1);
        fileInfo.setArchiveUserId(currentUser.getId());
        fileInfo.setArchiveTime(LocalDateTime.now());
        fileInfo.setArchiveRemark(request != null ? request.getArchiveRemark() : null);
        fileInfoMapper.updateById(fileInfo);
    }

    public void unarchive(Long id) {
        User currentUser = securityUtil.getCurrentUser();
        FileInfo fileInfo = fileInfoMapper.selectById(id);
        if (fileInfo == null) {
            throw new BusinessException("文件不存在");
        }

        if (!"BOSS".equals(currentUser.getRole()) && !currentUser.getDepartmentId().equals(fileInfo.getDepartmentId())) {
            throw new BusinessException("无权操作该文件");
        }

        fileInfo.setArchived(0);
        fileInfo.setArchiveUserId(null);
        fileInfo.setArchiveTime(null);
        fileInfo.setArchiveRemark(null);
        fileInfoMapper.updateById(fileInfo);
    }

    @Transactional
    @com.ghql.process_manager.common.OperLog("文件删除")
    public void delete(Long id) {
        User currentUser = securityUtil.getCurrentUser();
        FileInfo fileInfo = fileInfoMapper.selectById(id);
        if (fileInfo == null) {
            throw new BusinessException("文件不存在");
        }

        if (!"BOSS".equals(currentUser.getRole()) && !currentUser.getDepartmentId().equals(fileInfo.getDepartmentId())) {
            throw new BusinessException("无权删除该文件");
        }

        fileInfoMapper.deleteById(id);
        fileUtil.deleteFile(fileInfo.getFilePath());
    }

    public void moveToDirectory(Long id, Long directoryId) {
        User currentUser = securityUtil.getCurrentUser();
        FileInfo fileInfo = fileInfoMapper.selectById(id);
        if (fileInfo == null) {
            throw new BusinessException("文件不存在");
        }
        if (!"BOSS".equals(currentUser.getRole()) && !currentUser.getDepartmentId().equals(fileInfo.getDepartmentId())) {
            throw new BusinessException("无权移动该文件");
        }
        fileInfo.setDirectoryId(directoryId);
        fileInfoMapper.updateById(fileInfo);
    }

    public void rename(Long id, String originalName) {
        User currentUser = securityUtil.getCurrentUser();
        FileInfo fileInfo = fileInfoMapper.selectById(id);
        if (fileInfo == null) {
            throw new BusinessException("文件不存在");
        }
        if (!"BOSS".equals(currentUser.getRole()) && !currentUser.getDepartmentId().equals(fileInfo.getDepartmentId())) {
            throw new BusinessException("无权重命名该文件");
        }
        if (originalName == null || originalName.isBlank()) {
            throw new BusinessException("文件名不能为空");
        }
        fileInfo.setOriginalName(originalName.trim());
        fileInfoMapper.updateById(fileInfo);
    }
}
