package com.ghql.process_manager.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("file_share")
public class FileShare {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long fileId;
    private String shareToken;
    private String password;
    private LocalDateTime expireTime;
    private Integer downloadCount;
    private Integer maxDownloads;
    private Long createdBy;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
