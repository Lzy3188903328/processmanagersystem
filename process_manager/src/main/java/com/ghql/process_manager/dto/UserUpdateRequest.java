package com.ghql.process_manager.dto;

import lombok.Data;

@Data
public class UserUpdateRequest {
    private String realName;
    private String phone;
    private String email;
    private String avatar;
    private String role;
    private Long departmentId;
    private Integer status;
}
