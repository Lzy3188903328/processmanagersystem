package com.ghql.process_manager.controller;

import com.ghql.process_manager.common.PageResult;
import com.ghql.process_manager.common.Result;
import com.ghql.process_manager.dto.ChangePasswordRequest;
import com.ghql.process_manager.dto.UserCreateRequest;
import com.ghql.process_manager.dto.UserUpdateRequest;
import com.ghql.process_manager.entity.User;
import com.ghql.process_manager.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public Result<PageResult<User>> listPage(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String role) {
        return Result.success(userService.listPage(page, size, keyword, departmentId, role));
    }

    @GetMapping("/me")
    public Result<User> getCurrentUser() {
        return Result.success(userService.getCurrentUserInfo());
    }

    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        return Result.success(userService.getById(id));
    }

    @GetMapping("/by-department/{departmentId}")
    public Result<List<User>> getByDepartmentId(@PathVariable Long departmentId) {
        return Result.success(userService.getByDepartmentId(departmentId));
    }

    @GetMapping("/receivers")
    public Result<List<User>> getAvailableReceivers(
            @RequestParam(required = false) Long departmentId) {
        return Result.success(userService.getAvailableReceivers(departmentId));
    }

    @PostMapping
    public Result<Void> create(@Valid @RequestBody UserCreateRequest request) {
        userService.create(request);
        return Result.success("创建成功", null);
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody UserUpdateRequest request) {
        userService.update(id, request);
        return Result.success("修改成功", null);
    }

    @PutMapping("/{id}/disable")
    public Result<Void> disable(@PathVariable Long id) {
        userService.disable(id);
        return Result.success("已禁用", null);
    }

    @PutMapping("/{id}/enable")
    public Result<Void> enable(@PathVariable Long id) {
        userService.enable(id);
        return Result.success("已启用", null);
    }

    @PutMapping("/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id) {
        userService.resetPassword(id);
        return Result.success("密码已重置为123456", null);
    }

    @PutMapping("/change-password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(request.getUserId(), request.getOldPassword(), request.getNewPassword());
        return Result.success("密码修改成功", null);
    }

    @PostMapping("/avatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) throws java.io.IOException {
        String avatarUrl = userService.uploadAvatar(file);
        return Result.success("头像上传成功", avatarUrl);
    }
}
