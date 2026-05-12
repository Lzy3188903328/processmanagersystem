package com.ghql.process_manager.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ghql.process_manager.common.BusinessException;
import com.ghql.process_manager.common.PageResult;
import com.ghql.process_manager.dto.UserCreateRequest;
import com.ghql.process_manager.dto.UserUpdateRequest;
import com.ghql.process_manager.entity.Department;
import com.ghql.process_manager.entity.User;
import com.ghql.process_manager.mapper.DepartmentMapper;
import com.ghql.process_manager.mapper.UserMapper;
import com.ghql.process_manager.utils.FileUtil;
import com.ghql.process_manager.utils.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final DepartmentMapper departmentMapper;
    private final PasswordEncoder passwordEncoder;
    private final SecurityUtil securityUtil;
    private final FileUtil fileUtil;

    public PageResult<User> listPage(long page, long size, String keyword, Long departmentId, String role) {
        User currentUser = securityUtil.getCurrentUser();
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        if ("MANAGER".equals(currentUser.getRole())) {
            wrapper.eq(User::getDepartmentId, currentUser.getDepartmentId());
        }

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(User::getRealName, keyword)
                    .or().like(User::getUsername, keyword)
                    .or().like(User::getPhone, keyword));
        }
        if (departmentId != null) {
            wrapper.eq(User::getDepartmentId, departmentId);
        }
        if (role != null && !role.isEmpty()) {
            wrapper.eq(User::getRole, role);
        }
        wrapper.orderByDesc(User::getCreateTime);

        Page<User> result = userMapper.selectPage(new Page<>(page, size), wrapper);
        result.getRecords().forEach(u -> u.setPassword(null));
        return new PageResult<>(result.getRecords(), result.getTotal(), page, size);
    }

    public User getById(Long id) {
        User currentUser = securityUtil.getCurrentUser();
        User user = userMapper.selectById(id);
        if (user == null) {
            return null;
        }
        boolean isBoss = "BOSS".equals(currentUser.getRole());
        boolean isSelf = currentUser.getId().equals(id);
        boolean isSameDept = currentUser.getDepartmentId() != null
                && currentUser.getDepartmentId().equals(user.getDepartmentId());
        if (!isBoss && !isSelf && !isSameDept) {
            throw new BusinessException("无权查看该用户信息");
        }
        user.setPassword(null);
        return user;
    }

    public List<User> getByDepartmentId(Long departmentId) {
        User currentUser = securityUtil.getCurrentUser();
        if (!"BOSS".equals(currentUser.getRole()) && !currentUser.getDepartmentId().equals(departmentId)) {
            throw new BusinessException("无权查看其他部门员工");
        }
        List<User> users = userMapper.selectList(
                new LambdaQueryWrapper<User>()
                        .eq(User::getDepartmentId, departmentId)
                        .eq(User::getStatus, 1)
        );
        users.forEach(u -> u.setPassword(null));
        return users;
    }

    public List<User> getAvailableReceivers(Long departmentId) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (departmentId != null) {
            wrapper.eq(User::getDepartmentId, departmentId);
        }
        wrapper.eq(User::getStatus, 1);
        wrapper.ne(User::getRole, "BOSS");
        wrapper.orderByAsc(User::getId);
        List<User> users = userMapper.selectList(wrapper);
        users.forEach(u -> u.setPassword(null));
        return users;
    }

    @Transactional
    @com.ghql.process_manager.common.OperLog("创建用户")
    public void create(UserCreateRequest request) {
        if (!securityUtil.isBoss()) {
            throw new BusinessException("只有老板可以创建用户");
        }
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername())
        );
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword() != null ? request.getPassword() : "123456"));
        user.setRealName(request.getRealName());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setRole(request.getRole() != null ? request.getRole() : "EMPLOYEE");
        user.setDepartmentId(request.getDepartmentId());
        user.setStatus(1);
        userMapper.insert(user);
    }

    public void update(Long id, UserUpdateRequest request) {
        User currentUser = securityUtil.getCurrentUser();
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if ("BOSS".equals(currentUser.getRole())) {
            if (request.getRealName() != null) user.setRealName(request.getRealName());
            if (request.getPhone() != null) user.setPhone(request.getPhone());
            if (request.getEmail() != null) user.setEmail(request.getEmail());
            if (request.getAvatar() != null) user.setAvatar(request.getAvatar());
            if (request.getRole() != null) user.setRole(request.getRole());
            if (request.getDepartmentId() != null) user.setDepartmentId(request.getDepartmentId());
            if (request.getStatus() != null) user.setStatus(request.getStatus());
        } else if (id.equals(currentUser.getId())) {
            if (request.getRealName() != null) user.setRealName(request.getRealName());
            if (request.getPhone() != null) user.setPhone(request.getPhone());
            if (request.getEmail() != null) user.setEmail(request.getEmail());
            if (request.getAvatar() != null) user.setAvatar(request.getAvatar());
        } else {
            throw new BusinessException("无权修改其他用户信息");
        }
        userMapper.updateById(user);
    }

    @com.ghql.process_manager.common.OperLog("禁用用户")
    public void disable(Long id) {
        if (!securityUtil.isBoss()) {
            throw new BusinessException("只有老板可以禁用用户");
        }
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if ("BOSS".equals(user.getRole())) {
            throw new BusinessException("不能禁用老板账号");
        }
        user.setStatus(0);
        userMapper.updateById(user);
    }

    @com.ghql.process_manager.common.OperLog("启用用户")
    public void enable(Long id) {
        if (!securityUtil.isBoss()) {
            throw new BusinessException("只有老板可以启用用户");
        }
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setStatus(1);
        userMapper.updateById(user);
    }

    @com.ghql.process_manager.common.OperLog("重置密码")
    public void resetPassword(Long id) {
        if (!securityUtil.isBoss()) {
            throw new BusinessException("只有老板可以重置密码");
        }
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setPassword(passwordEncoder.encode("123456"));
        userMapper.updateById(user);
    }

    @Transactional
    @com.ghql.process_manager.common.OperLog("修改密码")
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User currentUser = securityUtil.getCurrentUser();
        if (!currentUser.getId().equals(userId)) {
            throw new BusinessException("只能修改自己的密码");
        }
        if (!passwordEncoder.matches(oldPassword, currentUser.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        currentUser.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(currentUser);
    }

    public User getCurrentUserInfo() {
        User user = securityUtil.getCurrentUser();
        if (user != null) {
            user.setPassword(null);
            if (user.getDepartmentId() != null) {
                Department dept = departmentMapper.selectById(user.getDepartmentId());
                if (dept != null) {
                    // 可以在返回中附加部门名称
                }
            }
        }
        return user;
    }

    @com.ghql.process_manager.common.OperLog("上传头像")
    public String uploadAvatar(MultipartFile file) throws IOException {
        User currentUser = securityUtil.getCurrentUser();
        if (file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new BusinessException("头像文件大小不能超过5MB");
        }
        String ext = fileUtil.getFileExtension(file.getOriginalFilename());
        if (!java.util.Set.of("png", "jpg", "jpeg", "gif").contains(ext)) {
            throw new BusinessException("头像仅支持 png、jpg、jpeg、gif 格式");
        }
        String storageName = java.util.UUID.randomUUID().toString().replace("-", "") + "." + ext;
        String relativePath = "avatar/" + storageName;
        fileUtil.saveFile(file, relativePath);
        String avatarUrl = "/upload/" + relativePath;
        if (currentUser.getAvatar() != null && currentUser.getAvatar().startsWith("/upload/avatar/")) {
            String oldRelativePath = currentUser.getAvatar().substring("/upload/".length());
            java.nio.file.Path oldPath = java.nio.file.Paths.get(fileUtil.getUploadBasePath(), oldRelativePath);
            java.nio.file.Files.deleteIfExists(oldPath);
        }
        currentUser.setAvatar(avatarUrl);
        userMapper.updateById(currentUser);
        return avatarUrl;
    }
}
