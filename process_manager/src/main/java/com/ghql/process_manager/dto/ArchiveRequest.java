package com.ghql.process_manager.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ArchiveRequest {

    @Size(max = 500, message = "归档备注不能超过500字")
    private String archiveRemark;
}
