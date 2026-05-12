package com.ghql.process_manager.controller;

import com.ghql.process_manager.common.PageResult;
import com.ghql.process_manager.common.Result;
import com.ghql.process_manager.dto.DepartmentRequest;
import com.ghql.process_manager.entity.Department;
import com.ghql.process_manager.entity.User;
import com.ghql.process_manager.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentService departmentService;

    @GetMapping
    public Result<List<Department>> listAll() {
        return Result.success(departmentService.listAll());
    }

    @GetMapping("/page")
    public Result<PageResult<Department>> listPage(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long size,
            @RequestParam(required = false) String keyword) {
        return Result.success(departmentService.listPage(page, size, keyword));
    }

    @GetMapping("/{id}")
    public Result<Department> getById(@PathVariable Long id) {
        return Result.success(departmentService.getById(id));
    }

    @PostMapping
    public Result<Void> add(@RequestBody DepartmentRequest request) {
        departmentService.add(request);
        return Result.success("添加成功", null);
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody DepartmentRequest request) {
        departmentService.update(id, request);
        return Result.success("修改成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        departmentService.delete(id);
        return Result.success("删除成功", null);
    }

    @GetMapping("/{id}/users")
    public Result<List<User>> getDepartmentUsers(@PathVariable Long id) {
        return Result.success(departmentService.getDepartmentUsers(id));
    }
}
