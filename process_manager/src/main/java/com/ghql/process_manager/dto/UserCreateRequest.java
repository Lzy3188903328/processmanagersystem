package com.ghql.process_manager.dto;

import lombok.Data;

@Data
public class UserCreateRequest {
    private String username;
    private String password;
    private String realName;
    private String phone;
    private String email;
    private String role;
    private Long departmentId;
}
