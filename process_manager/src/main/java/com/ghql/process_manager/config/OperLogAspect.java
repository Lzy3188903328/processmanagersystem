package com.ghql.process_manager.config;

import com.ghql.process_manager.common.OperLog;
import com.ghql.process_manager.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

@Aspect
@Component
@RequiredArgsConstructor
public class OperLogAspect {

    private final OperationLogService operationLogService;

    @Around("@annotation(com.ghql.process_manager.common.OperLog)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        OperLog operLog = method.getAnnotation(OperLog.class);

        String methodName = method.getDeclaringClass().getSimpleName() + "." + method.getName();
        String operationType = operLog.value().isEmpty() ? methodName : operLog.value();
        String content = operationType;

        Object result;
        try {
            result = joinPoint.proceed();
            operationLogService.log(operationType, content + " - 成功");
        } catch (Throwable e) {
            operationLogService.log(operationType, content + " - 失败: " + e.getMessage());
            throw e;
        }
        return result;
    }
}
