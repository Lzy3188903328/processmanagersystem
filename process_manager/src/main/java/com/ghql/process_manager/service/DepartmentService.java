package com.ghql.process_manager.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ghql.process_manager.common.BusinessException;
import com.ghql.process_manager.common.PageResult;
import com.ghql.process_manager.dto.DepartmentRequest;
import com.ghql.process_manager.entity.Department;
import com.ghql.process_manager.entity.User;
import com.ghql.process_manager.mapper.DepartmentMapper;
import com.ghql.process_manager.mapper.UserMapper;
import com.ghql.process_manager.utils.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentMapper departmentMapper;
    private final UserMapper userMapper;
    private final SecurityUtil securityUtil;

    public List<Department> listAll() {
        return departmentMapper.selectList(
                new LambdaQueryWrapper<Department>().orderByAsc(Department::getId)
        );
    }

    public PageResult<Department> listPage(long page, long size, String keyword) {
        LambdaQueryWrapper<Department> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Department::getDepartmentName, keyword)
                    .or().like(Department::getDepartmentCode, keyword);
        }
        wrapper.orderByAsc(Department::getId);
        Page<Department> result = departmentMapper.selectPage(new Page<>(page, size), wrapper);
        return new PageResult<>(result.getRecords(), result.getTotal(), page, size);
    }

    public Department getById(Long id) {
        return departmentMapper.selectById(id);
    }

    public void add(DepartmentRequest request) {
        if (!securityUtil.isBoss()) {
            throw new BusinessException("只有老板可以管理部门");
        }
        Long count = departmentMapper.selectCount(
                new LambdaQueryWrapper<Department>().eq(Department::getDepartmentCode, request.getDepartmentCode())
        );
        if (count > 0) {
            throw new BusinessException("部门编码已存在");
        }
        Department dept = new Department();
        dept.setDepartmentName(request.getDepartmentName());
        dept.setDepartmentCode(request.getDepartmentCode());
        dept.setDescription(request.getDescription());
        departmentMapper.insert(dept);
    }

    public void update(Long id, DepartmentRequest request) {
        if (!securityUtil.isBoss()) {
            throw new BusinessException("只有老板可以管理部门");
        }
        Department dept = departmentMapper.selectById(id);
        if (dept == null) {
            throw new BusinessException("部门不存在");
        }
        if (!dept.getDepartmentCode().equals(request.getDepartmentCode())) {
            Long count = departmentMapper.selectCount(
                    new LambdaQueryWrapper<Department>().eq(Department::getDepartmentCode, request.getDepartmentCode())
            );
            if (count > 0) {
                throw new BusinessException("部门编码已存在");
            }
        }
        dept.setDepartmentName(request.getDepartmentName());
        dept.setDepartmentCode(request.getDepartmentCode());
        dept.setDescription(request.getDescription());
        departmentMapper.updateById(dept);
    }

    @Transactional
    @com.ghql.process_manager.common.OperLog("删除部门")
    public void delete(Long id) {
        if (!securityUtil.isBoss()) {
            throw new BusinessException("只有老板可以管理部门");
        }
        Long userCount = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getDepartmentId, id)
        );
        if (userCount > 0) {
            throw new BusinessException("该部门下还有员工，不能删除");
        }
        departmentMapper.deleteById(id);
    }

    public List<User> getDepartmentUsers(Long departmentId) {
        return userMapper.selectList(
                new LambdaQueryWrapper<User>()
                        .eq(User::getDepartmentId, departmentId)
                        .eq(User::getStatus, 1)
                        .orderByAsc(User::getId)
        );
    }
}
