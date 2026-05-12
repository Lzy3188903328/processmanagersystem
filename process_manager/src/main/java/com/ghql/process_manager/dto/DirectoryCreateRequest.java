package com.ghql.process_manager.dto;

import lombok.Data;

@Data
public class DirectoryCreateRequest {
    private String directoryName;
    private Long parentId;
    private Long departmentId;
}
