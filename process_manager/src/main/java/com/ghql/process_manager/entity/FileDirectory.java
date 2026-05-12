package com.ghql.process_manager.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("file_directory")
public class FileDirectory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String directoryName;
    private Long parentId;
    private Long departmentId;
    private Long creatorId;
    private String creatorName;
    private Integer sortOrder;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
