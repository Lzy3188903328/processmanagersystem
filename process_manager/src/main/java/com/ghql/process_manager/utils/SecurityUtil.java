package com.ghql.process_manager.utils;

import com.ghql.process_manager.entity.User;
import com.ghql.process_manager.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SecurityUtil {

    private final UserMapper userMapper;

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        String username = authentication.getName();
        return userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
    }

    public Long getCurrentUserId() {
        User user = getCurrentUser();
        return user != null ? user.getId() : null;
    }

    public String getCurrentRole() {
        User user = getCurrentUser();
        return user != null ? user.getRole() : null;
    }

    public Long getCurrentDepartmentId() {
        User user = getCurrentUser();
        return user != null ? user.getDepartmentId() : null;
    }

    public boolean isBoss() {
        return "BOSS".equals(getCurrentRole());
    }

    public boolean isManager() {
        return "MANAGER".equals(getCurrentRole());
    }
}
