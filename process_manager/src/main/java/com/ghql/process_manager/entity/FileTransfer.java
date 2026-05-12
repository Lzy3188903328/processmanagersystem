package com.ghql.process_manager.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("file_transfer")
public class FileTransfer {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long fileId;
    private Long senderId;
    private String senderName;
    private Long senderDepartmentId;
    private String senderDepartmentName;
    private Long receiverId;
    private String receiverName;
    private Long receiverDepartmentId;
    private String receiverDepartmentName;
    private String fileName;
    private Long fileSize;
    private String fileType;
    private String sendRemark;
    private String status;
    private Integer readStatus;
    private LocalDateTime receiveTime;
    private String rejectRemark;
    private Integer archived;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
