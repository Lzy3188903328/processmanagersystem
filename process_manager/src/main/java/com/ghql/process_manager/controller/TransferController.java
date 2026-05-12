package com.ghql.process_manager.controller;

import com.ghql.process_manager.common.PageResult;
import com.ghql.process_manager.common.Result;
import com.ghql.process_manager.dto.RejectRequest;
import com.ghql.process_manager.dto.SendFileRequest;
import com.ghql.process_manager.entity.FileTransfer;
import com.ghql.process_manager.service.TransferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;

    @PostMapping("/send")
    public Result<Void> sendFile(@Valid @RequestBody SendFileRequest request) {
        transferService.sendFile(request);
        return Result.success("发送成功", null);
    }

    @GetMapping("/sent")
    public Result<PageResult<FileTransfer>> listSent(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long size) {
        return Result.success(transferService.listSent(page, size));
    }

    @GetMapping("/received")
    public Result<PageResult<FileTransfer>> listReceived(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long size,
            @RequestParam(required = false) String status) {
        return Result.success(transferService.listReceived(page, size, status));
    }

    @PutMapping("/{id}/receive")
    public Result<Void> receiveFile(@PathVariable Long id,
                                     @RequestParam(value = "directoryId", required = false) Long directoryId) {
        transferService.receiveFile(id, directoryId);
        return Result.success("接收成功", null);
    }

    @PutMapping("/{id}/reject")
    public Result<Void> rejectFile(@PathVariable Long id, @RequestBody(required = false) RejectRequest request) {
        transferService.rejectFile(id, request);
        return Result.success("已拒收", null);
    }

    @PutMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable Long id) {
        transferService.markAsRead(id);
        return Result.success("已标记为已读", null);
    }

    @GetMapping("/unread-count")
    public Result<Long> getUnreadCount() {
        return Result.success(transferService.getUnreadCount());
    }

    @PutMapping("/{id}/recall")
    public Result<Void> recallFile(@PathVariable Long id) {
        transferService.recallFile(id);
        return Result.success("已撤回", null);
    }

    @GetMapping("/admin")
    public Result<PageResult<FileTransfer>> listAllTransfers(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long size,
            @RequestParam(required = false) Long senderDepartmentId,
            @RequestParam(required = false) Long receiverDepartmentId,
            @RequestParam(required = false) Long senderId,
            @RequestParam(required = false) Long receiverId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        return Result.success(transferService.listAllTransfers(page, size, senderDepartmentId,
                receiverDepartmentId, senderId, receiverId, status, startTime, endTime));
    }
}
