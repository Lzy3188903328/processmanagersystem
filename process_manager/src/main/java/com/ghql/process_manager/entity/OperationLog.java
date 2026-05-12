package com.ghql.process_manager.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("operation_log")
public class OperationLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String username;
    private String operationType;
    private String operationContent;
    private String ipAddress;
    private String ipLocation;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
