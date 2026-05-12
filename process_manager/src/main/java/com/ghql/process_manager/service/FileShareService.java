package com.ghql.process_manager.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ghql.process_manager.common.BusinessException;
import com.ghql.process_manager.entity.FileInfo;
import com.ghql.process_manager.entity.FileShare;
import com.ghql.process_manager.entity.User;
import com.ghql.process_manager.mapper.FileInfoMapper;
import com.ghql.process_manager.mapper.FileShareMapper;
import com.ghql.process_manager.utils.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileShareService {

    private final FileShareMapper fileShareMapper;
    private final FileInfoMapper fileInfoMapper;
    private final FileService fileService;
    private final SecurityUtil securityUtil;

    public FileShare createShare(Long fileId, String password, Integer expireMinutes, Integer maxDownloads) {
        User currentUser = securityUtil.getCurrentUser();
        FileInfo fileInfo = fileInfoMapper.selectById(fileId);
        if (fileInfo == null) {
            throw new BusinessException("文件不存在");
        }
        if (!"BOSS".equals(currentUser.getRole()) && !currentUser.getDepartmentId().equals(fileInfo.getDepartmentId())) {
            throw new BusinessException("无权分享该文件");
        }

        FileShare share = new FileShare();
        share.setFileId(fileId);
        share.setShareToken(UUID.randomUUID().toString().replace("-", ""));
        share.setPassword(password != null && !password.isBlank() ? password : null);
        share.setExpireTime(expireMinutes != null ? LocalDateTime.now().plusMinutes(expireMinutes) : null);
        share.setDownloadCount(0);
        share.setMaxDownloads(maxDownloads);
        share.setCreatedBy(currentUser.getId());
        fileShareMapper.insert(share);
        return share;
    }

    public Resource downloadByShareToken(String token, String password) {
        FileShare share = fileShareMapper.selectOne(
                new LambdaQueryWrapper<FileShare>().eq(FileShare::getShareToken, token)
        );
        if (share == null) {
            throw new BusinessException("分享链接不存在");
        }
        if (share.getExpireTime() != null && share.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("分享链接已过期");
        }
        if (share.getMaxDownloads() != null && share.getDownloadCount() >= share.getMaxDownloads()) {
            throw new BusinessException("分享链接下载次数已用完");
        }
        if (share.getPassword() != null && !share.getPassword().equals(password)) {
            throw new BusinessException("分享密码错误");
        }

        share.setDownloadCount(share.getDownloadCount() + 1);
        fileShareMapper.updateById(share);

        FileInfo fileInfo = fileInfoMapper.selectById(share.getFileId());
        if (fileInfo == null) {
            throw new BusinessException("文件不存在");
        }
        return fileService.loadFileResource(fileInfo);
    }

    public FileInfo getShareFileInfo(String token) {
        FileShare share = fileShareMapper.selectOne(
                new LambdaQueryWrapper<FileShare>().eq(FileShare::getShareToken, token)
        );
        if (share == null) {
            throw new BusinessException("分享链接不存在");
        }
        if (share.getExpireTime() != null && share.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("分享链接已过期");
        }
        FileInfo fileInfo = fileInfoMapper.selectById(share.getFileId());
        if (fileInfo == null) {
            throw new BusinessException("文件不存在");
        }
        fileInfo.setFilePath(null);
        return fileInfo;
    }
}
