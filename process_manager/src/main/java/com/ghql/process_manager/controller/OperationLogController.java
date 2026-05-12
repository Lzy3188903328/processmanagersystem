package com.ghql.process_manager.controller;

import com.ghql.process_manager.common.PageResult;
import com.ghql.process_manager.common.Result;
import com.ghql.process_manager.entity.OperationLog;
import com.ghql.process_manager.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/operation-logs")
@RequiredArgsConstructor
public class OperationLogController {

    private final OperationLogService operationLogService;

    @GetMapping
    public Result<PageResult<OperationLog>> listLogs(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long size,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        return Result.success(operationLogService.listLogs(page, size, operationType, username, startTime, endTime));
    }
}
