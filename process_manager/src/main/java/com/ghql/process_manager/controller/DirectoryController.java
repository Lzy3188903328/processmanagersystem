package com.ghql.process_manager.controller;

import com.ghql.process_manager.common.Result;
import com.ghql.process_manager.dto.DirectoryCreateRequest;
import com.ghql.process_manager.entity.FileDirectory;
import com.ghql.process_manager.service.DirectoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/directories")
@RequiredArgsConstructor
public class DirectoryController {

    private final DirectoryService directoryService;

    @GetMapping
    public Result<List<FileDirectory>> list(@RequestParam(required = false) Long departmentId) {
        return Result.success(directoryService.listByDepartment(departmentId));
    }

    @PostMapping
    public Result<FileDirectory> create(@RequestBody DirectoryCreateRequest request) {
        return Result.success("创建成功", directoryService.create(request));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody String directoryName) {
        directoryService.update(id, directoryName.replace("\"", ""));
        return Result.success("修改成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        directoryService.delete(id);
        return Result.success("删除成功", null);
    }
}
