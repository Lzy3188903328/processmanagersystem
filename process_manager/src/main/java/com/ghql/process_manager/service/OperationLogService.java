package com.ghql.process_manager.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ghql.process_manager.common.PageResult;
import com.ghql.process_manager.entity.OperationLog;
import com.ghql.process_manager.entity.User;
import com.ghql.process_manager.mapper.OperationLogMapper;
import com.ghql.process_manager.utils.SecurityUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Slf4j
@Service
@RequiredArgsConstructor
public class OperationLogService {

    private final OperationLogMapper operationLogMapper;
    private final SecurityUtil securityUtil;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public void log(String operationType, String operationContent) {
        OperationLog log = new OperationLog();
        User currentUser = securityUtil.getCurrentUser();
        if (currentUser != null) {
            log.setUserId(currentUser.getId());
            log.setUsername(currentUser.getUsername());
        }
        log.setOperationType(operationType);
        log.setOperationContent(operationContent);
        String ip = getClientIp();
        log.setIpAddress(ip);
        log.setIpLocation(getIpLocation(ip));
        operationLogMapper.insert(log);
    }

    public PageResult<OperationLog> listLogs(long page, long size, String operationType, String username, String startTime, String endTime) {
        User currentUser = securityUtil.getCurrentUser();
        if (!"BOSS".equals(currentUser.getRole())) {
            throw new com.ghql.process_manager.common.BusinessException("只有老板可以查看操作日志");
        }

        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        if (operationType != null && !operationType.isEmpty()) {
            wrapper.eq(OperationLog::getOperationType, operationType);
        }
        if (username != null && !username.isEmpty()) {
            wrapper.like(OperationLog::getUsername, username);
        }
        if (startTime != null && !startTime.isEmpty()) {
            wrapper.ge(OperationLog::getCreateTime, startTime);
        }
        if (endTime != null && !endTime.isEmpty()) {
            wrapper.le(OperationLog::getCreateTime, endTime + " 23:59:59");
        }
        wrapper.orderByDesc(OperationLog::getCreateTime);

        Page<OperationLog> result = operationLogMapper.selectPage(new Page<>(page, size), wrapper);
        return new PageResult<>(result.getRecords(), result.getTotal(), page, size);
    }

    private String getClientIp() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs == null) return "unknown";
            HttpServletRequest request = attrs.getRequest();
            String ip = request.getHeader("X-Forwarded-For");
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("X-Real-IP");
            }
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getRemoteAddr();
            }
            if (ip != null && ip.contains(",")) {
                ip = ip.split(",")[0].trim();
            }
            return ip;
        } catch (Exception e) {
            return "unknown";
        }
    }

    private String getIpLocation(String ip) {
        if (ip == null || ip.isEmpty() || "unknown".equals(ip) || ip.startsWith("127.") || ip.startsWith("0:") || "0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            return "本地";
        }
        try {
            String response = restClient.get()
                    .uri("http://ip-api.com/json/{ip}?lang=zh-CN", ip)
                    .retrieve()
                    .body(String.class);
            JsonNode node = objectMapper.readTree(response);
            if ("success".equals(node.path("status").asText())) {
                String country = node.path("country").asText("");
                String region = node.path("regionName").asText("");
                String city = node.path("city").asText("");
                StringBuilder sb = new StringBuilder();
                if (!country.isEmpty()) sb.append(country);
                if (!region.isEmpty() && !region.equals(country)) sb.append(" ").append(region);
                if (!city.isEmpty() && !city.equals(region)) sb.append(" ").append(city);
                return sb.toString().trim();
            }
            return "未知";
        } catch (Exception e) {
            log.warn("IP归属地查询失败: ip={}", ip, e);
            return "未知";
        }
    }
}
