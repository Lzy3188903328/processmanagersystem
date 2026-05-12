package com.ghql.process_manager.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ghql.process_manager.common.BusinessException;
import com.ghql.process_manager.common.PageResult;
import com.ghql.process_manager.dto.ArchiveRequest;
import com.ghql.process_manager.dto.RejectRequest;
import com.ghql.process_manager.dto.SendFileRequest;
import com.ghql.process_manager.entity.*;
import com.ghql.process_manager.mapper.DepartmentMapper;
import com.ghql.process_manager.mapper.FileInfoMapper;
import com.ghql.process_manager.mapper.FileTransferMapper;
import com.ghql.process_manager.mapper.UserMapper;
import com.ghql.process_manager.utils.FileUtil;
import com.ghql.process_manager.utils.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final FileTransferMapper fileTransferMapper;
    private final FileInfoMapper fileInfoMapper;
    private final UserMapper userMapper;
    private final DepartmentMapper departmentMapper;
    private final SecurityUtil securityUtil;
    private final FileUtil fileUtil;

    @Transactional
    @com.ghql.process_manager.common.OperLog("文件发送")
    public void sendFile(SendFileRequest request) {
        User currentUser = securityUtil.getCurrentUser();
        if (currentUser == null) {
            throw new BusinessException("未登录");
        }

        FileInfo file = fileInfoMapper.selectById(request.getFileId());
        if (file == null) {
            throw new BusinessException("文件不存在");
        }

        if (!"BOSS".equals(currentUser.getRole())) {
            if (!file.getDepartmentId().equals(currentUser.getDepartmentId())) {
                throw new BusinessException("只能发送自己部门工作区的文件");
            }
        }

        User receiver = userMapper.selectById(request.getReceiverId());
        if (receiver == null || receiver.getStatus() == 0) {
            throw new BusinessException("接收人不存在或已禁用");
        }

        Department senderDept = departmentMapper.selectById(currentUser.getDepartmentId());
        Department receiverDept = departmentMapper.selectById(receiver.getDepartmentId());

        FileTransfer transfer = new FileTransfer();
        transfer.setFileId(file.getId());
        transfer.setSenderId(currentUser.getId());
        transfer.setSenderName(currentUser.getRealName());
        transfer.setSenderDepartmentId(currentUser.getDepartmentId());
        transfer.setSenderDepartmentName(senderDept != null ? senderDept.getDepartmentName() : "");
        transfer.setReceiverId(receiver.getId());
        transfer.setReceiverName(receiver.getRealName());
        transfer.setReceiverDepartmentId(receiver.getDepartmentId());
        transfer.setReceiverDepartmentName(receiverDept != null ? receiverDept.getDepartmentName() : "");
        transfer.setFileName(file.getOriginalName());
        transfer.setFileSize(file.getFileSize());
        transfer.setFileType(file.getFileType());
        transfer.setSendRemark(request.getSendRemark());
        transfer.setStatus("PENDING");
        transfer.setReadStatus(0);
        transfer.setArchived(0);
        fileTransferMapper.insert(transfer);
    }

    public PageResult<FileTransfer> listSent(long page, long size) {
        User currentUser = securityUtil.getCurrentUser();
        LambdaQueryWrapper<FileTransfer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FileTransfer::getSenderId, currentUser.getId());
        wrapper.orderByDesc(FileTransfer::getCreateTime);
        Page<FileTransfer> result = fileTransferMapper.selectPage(new Page<>(page, size), wrapper);
        return new PageResult<>(result.getRecords(), result.getTotal(), page, size);
    }

    public PageResult<FileTransfer> listReceived(long page, long size, String status) {
        User currentUser = securityUtil.getCurrentUser();
        LambdaQueryWrapper<FileTransfer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FileTransfer::getReceiverId, currentUser.getId());
        if (status != null && !status.isEmpty()) {
            wrapper.eq(FileTransfer::getStatus, status);
        }
        wrapper.orderByDesc(FileTransfer::getCreateTime);
        Page<FileTransfer> result = fileTransferMapper.selectPage(new Page<>(page, size), wrapper);
        return new PageResult<>(result.getRecords(), result.getTotal(), page, size);
    }

    @Transactional
    @com.ghql.process_manager.common.OperLog("文件接收")
    public void receiveFile(Long transferId, Long directoryId) {
        User currentUser = securityUtil.getCurrentUser();
        FileTransfer transfer = fileTransferMapper.selectById(transferId);
        if (transfer == null) {
            throw new BusinessException("流转记录不存在");
        }
        if (!transfer.getReceiverId().equals(currentUser.getId())) {
            throw new BusinessException("只能接收发送给自己的文件");
        }
        if (!"PENDING".equals(transfer.getStatus())) {
            throw new BusinessException("当前状态不能进行接收操作");
        }
        transfer.setStatus("RECEIVED");
        transfer.setReadStatus(1);
        transfer.setReceiveTime(LocalDateTime.now());
        fileTransferMapper.updateById(transfer);

        // 将文件物理复制到接收方部门的目录中
        FileInfo originalFile = fileInfoMapper.selectById(transfer.getFileId());
        if (originalFile != null) {
            try {
                String copiedFilePath = fileUtil.copyFile(currentUser.getDepartmentId(), originalFile.getFilePath(), originalFile.getOriginalName());
                FileInfo receivedFile = new FileInfo();
                receivedFile.setOriginalName(originalFile.getOriginalName());
                receivedFile.setStorageName(copiedFilePath.substring(copiedFilePath.lastIndexOf(java.io.File.separator) + 1));
                receivedFile.setFileSize(originalFile.getFileSize());
                receivedFile.setFileType(originalFile.getFileType());
                receivedFile.setFilePath(copiedFilePath);
                receivedFile.setDepartmentId(currentUser.getDepartmentId());
                receivedFile.setDirectoryId(directoryId);
                receivedFile.setUploaderId(currentUser.getId());
                receivedFile.setUploaderName(currentUser.getRealName());
                receivedFile.setArchived(0);
                fileInfoMapper.insert(receivedFile);
            } catch (Exception e) {
                throw new BusinessException("文件接收失败: " + e.getMessage());
            }
        }
    }

    public void rejectFile(Long transferId, RejectRequest request) {
        User currentUser = securityUtil.getCurrentUser();
        FileTransfer transfer = fileTransferMapper.selectById(transferId);
        if (transfer == null) {
            throw new BusinessException("流转记录不存在");
        }
        if (!transfer.getReceiverId().equals(currentUser.getId())) {
            throw new BusinessException("只能拒收发送给自己的文件");
        }
        if (!"PENDING".equals(transfer.getStatus())) {
            throw new BusinessException("当前状态不能进行拒收操作");
        }
        transfer.setStatus("REJECTED");
        transfer.setReadStatus(1);
        transfer.setReceiveTime(LocalDateTime.now());
        transfer.setRejectRemark(request != null ? request.getRejectRemark() : null);
        fileTransferMapper.updateById(transfer);
    }

    public PageResult<FileTransfer> listAllTransfers(long page, long size, Long senderDepartmentId,
                                                      Long receiverDepartmentId, Long senderId,
                                                      Long receiverId, String status,
                                                      String startTime, String endTime) {
        User currentUser = securityUtil.getCurrentUser();
        if (!"BOSS".equals(currentUser.getRole())) {
            throw new BusinessException("只有老板可以查看所有文件流转记录");
        }

        LambdaQueryWrapper<FileTransfer> wrapper = new LambdaQueryWrapper<>();
        if (senderDepartmentId != null) {
            wrapper.eq(FileTransfer::getSenderDepartmentId, senderDepartmentId);
        }
        if (receiverDepartmentId != null) {
            wrapper.eq(FileTransfer::getReceiverDepartmentId, receiverDepartmentId);
        }
        if (senderId != null) {
            wrapper.eq(FileTransfer::getSenderId, senderId);
        }
        if (receiverId != null) {
            wrapper.eq(FileTransfer::getReceiverId, receiverId);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(FileTransfer::getStatus, status);
        }
        if (startTime != null && !startTime.isEmpty()) {
            wrapper.ge(FileTransfer::getCreateTime, startTime);
        }
        if (endTime != null && !endTime.isEmpty()) {
            wrapper.le(FileTransfer::getCreateTime, endTime + " 23:59:59");
        }
        wrapper.orderByDesc(FileTransfer::getCreateTime);

        Page<FileTransfer> result = fileTransferMapper.selectPage(new Page<>(page, size), wrapper);
        return new PageResult<>(result.getRecords(), result.getTotal(), page, size);
    }

    public void markAsRead(Long transferId) {
        User currentUser = securityUtil.getCurrentUser();
        FileTransfer transfer = fileTransferMapper.selectById(transferId);
        if (transfer == null) {
            throw new BusinessException("流转记录不存在");
        }
        if (!transfer.getReceiverId().equals(currentUser.getId())) {
            throw new BusinessException("只能标记自己的文件");
        }
        transfer.setReadStatus(1);
        fileTransferMapper.updateById(transfer);
    }

    public long getUnreadCount() {
        User currentUser = securityUtil.getCurrentUser();
        return fileTransferMapper.selectCount(
                new LambdaQueryWrapper<FileTransfer>()
                        .eq(FileTransfer::getReceiverId, currentUser.getId())
                        .eq(FileTransfer::getStatus, "PENDING")
                        .eq(FileTransfer::getReadStatus, 0)
        );
    }

    @com.ghql.process_manager.common.OperLog("文件撤回")
    public void recallFile(Long transferId) {
        User currentUser = securityUtil.getCurrentUser();
        FileTransfer transfer = fileTransferMapper.selectById(transferId);
        if (transfer == null) {
            throw new BusinessException("流转记录不存在");
        }
        if (!transfer.getSenderId().equals(currentUser.getId())) {
            throw new BusinessException("只能撤回自己发送的文件");
        }
        if (!"PENDING".equals(transfer.getStatus())) {
            throw new BusinessException("只能撤回待接收的文件");
        }
        transfer.setStatus("RECALLED");
        transfer.setReadStatus(1);
        fileTransferMapper.updateById(transfer);
    }
}
