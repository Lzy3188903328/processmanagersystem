package com.ghql.process_manager.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ghql.process_manager.common.BusinessException;
import com.ghql.process_manager.common.PageResult;
import com.ghql.process_manager.dto.*;
import com.ghql.process_manager.entity.Department;
import com.ghql.process_manager.entity.FileInfo;
import com.ghql.process_manager.entity.FileTransfer;
import com.ghql.process_manager.entity.User;
import com.ghql.process_manager.mapper.DepartmentMapper;
import com.ghql.process_manager.mapper.FileInfoMapper;
import com.ghql.process_manager.mapper.FileTransferMapper;
import com.ghql.process_manager.mapper.UserMapper;
import com.ghql.process_manager.utils.JwtUtil;
import com.ghql.process_manager.utils.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final DepartmentMapper departmentMapper;
    private final FileInfoMapper fileInfoMapper;
    private final FileTransferMapper fileTransferMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final SecurityUtil securityUtil;

    public LoginResponse login(LoginRequest request) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername())
        );
        if (user == null) {
            throw new BusinessException("用户名不存在");
        }
        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("密码错误");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole(), user.getDepartmentId());

        String departmentName = null;
        if (user.getDepartmentId() != null) {
            Department dept = departmentMapper.selectById(user.getDepartmentId());
            if (dept != null) {
                departmentName = dept.getDepartmentName();
            }
        }

        return LoginResponse.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .role(user.getRole())
                .departmentId(user.getDepartmentId())
                .departmentName(departmentName)
                .build();
    }

    public void register(RegisterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException("两次密码不一致");
        }
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername())
        );
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }
        if (request.getDepartmentId() == null && !"BOSS".equals(request.getRole())) {
            throw new BusinessException("请选择所属部门");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setDepartmentId(request.getDepartmentId());
        // 设置角色，自注册只允许 EMPLOYEE 和 MANAGER
        String role = request.getRole();
        if (role == null || role.isEmpty()) {
            role = "EMPLOYEE";
        }
        if ("BOSS".equals(role)) {
            throw new BusinessException("不允许自注册BOSS角色");
        }
        user.setRole(role);
        user.setStatus(1);
        userMapper.insert(user);
    }

    public Map<String, Object> getStatistics() {
        User currentUser = securityUtil.getCurrentUser();
        if (currentUser == null) {
            throw new BusinessException("未登录");
        }

        Map<String, Object> stats = new HashMap<>();

        if ("BOSS".equals(currentUser.getRole())) {
            stats.put("departmentCount", departmentMapper.selectCount(null));
            stats.put("userCount", userMapper.selectCount(
                    new LambdaQueryWrapper<User>().eq(User::getStatus, 1)
            ));
            stats.put("fileCount", fileInfoMapper.selectCount(null));
            stats.put("todayUploadCount", getTodayUploadCount(null));
            stats.put("todaySendCount", getTodaySendCount(null));
            stats.put("pendingReceiveCount", fileTransferMapper.selectCount(
                    new LambdaQueryWrapper<FileTransfer>().eq(FileTransfer::getStatus, "PENDING")
            ));
            stats.put("archivedCount", fileInfoMapper.selectCount(
                    new LambdaQueryWrapper<FileInfo>().eq(FileInfo::getArchived, 1)
            ));
        } else if ("MANAGER".equals(currentUser.getRole())) {
            Long deptId = currentUser.getDepartmentId();
            stats.put("fileCount", fileInfoMapper.selectCount(
                    new LambdaQueryWrapper<FileInfo>().eq(FileInfo::getDepartmentId, deptId)
            ));
            stats.put("userCount", userMapper.selectCount(
                    new LambdaQueryWrapper<User>().eq(User::getDepartmentId, deptId).eq(User::getStatus, 1)
            ));
            stats.put("todayUploadCount", getTodayUploadCount(deptId));
            stats.put("pendingReceiveCount", fileTransferMapper.selectCount(
                    new LambdaQueryWrapper<FileTransfer>()
                            .eq(FileTransfer::getReceiverId, currentUser.getId())
                            .eq(FileTransfer::getStatus, "PENDING")
            ));
        } else {
            Long userId = currentUser.getId();
            stats.put("myUploadCount", fileInfoMapper.selectCount(
                    new LambdaQueryWrapper<FileInfo>().eq(FileInfo::getUploaderId, userId)
            ));
            stats.put("mySendCount", fileTransferMapper.selectCount(
                    new LambdaQueryWrapper<FileTransfer>().eq(FileTransfer::getSenderId, userId)
            ));
            stats.put("myReceivedCount", fileTransferMapper.selectCount(
                    new LambdaQueryWrapper<FileTransfer>()
                            .eq(FileTransfer::getReceiverId, userId)
                            .eq(FileTransfer::getStatus, "RECEIVED")
            ));
            stats.put("pendingReceiveCount", fileTransferMapper.selectCount(
                    new LambdaQueryWrapper<FileTransfer>()
                            .eq(FileTransfer::getReceiverId, userId)
                            .eq(FileTransfer::getStatus, "PENDING")
            ));
        }
        return stats;
    }

    private Long getTodayUploadCount(Long departmentId) {
        LambdaQueryWrapper<FileInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.apply("DATE(create_time) = CURDATE()");
        if (departmentId != null) {
            wrapper.eq(FileInfo::getDepartmentId, departmentId);
        }
        return fileInfoMapper.selectCount(wrapper);
    }

    private Long getTodaySendCount(Long departmentId) {
        LambdaQueryWrapper<FileTransfer> wrapper = new LambdaQueryWrapper<>();
        wrapper.apply("DATE(create_time) = CURDATE()");
        if (departmentId != null) {
            wrapper.eq(FileTransfer::getSenderDepartmentId, departmentId);
        }
        return fileTransferMapper.selectCount(wrapper);
    }
}
