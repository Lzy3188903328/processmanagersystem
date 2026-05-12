package com.ghql.process_manager.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SendFileRequest {

    @NotNull(message = "文件ID不能为空")
    private Long fileId;

    @NotNull(message = "接收人ID不能为空")
    private Long receiverId;

    private String sendRemark;
}
