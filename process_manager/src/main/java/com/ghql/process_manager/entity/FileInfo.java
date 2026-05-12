package com.ghql.process_manager.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("file_info")
public class FileInfo {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String originalName;
    private String storageName;
    private Long fileSize;
    private String fileType;
    private String filePath;
    private Long departmentId;
    private Long directoryId;
    private Long uploaderId;
    private String uploaderName;
    private Integer archived;
    private Long archiveUserId;
    private LocalDateTime archiveTime;
    private String archiveRemark;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
