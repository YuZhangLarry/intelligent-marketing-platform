package com.zy.aiIntelligent.infrastructure.log.aspect;

import cn.dev33.satoken.stp.StpUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zy.aiIntelligent.domain.log.entities.OperationLog;
import com.zy.aiIntelligent.domain.log.enums.OperationType;
import com.zy.aiIntelligent.domain.log.service.OperationLogService;
import com.zy.aiIntelligent.infrastructure.log.util.SensitiveUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * 操作日志AOP切面
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final OperationLogService operationLogService;
    private final SensitiveUtil sensitiveUtil;
    private final ObjectMapper objectMapper;

    /**
     * 定义切点：拦截所有Controller的POST/PUT/DELETE方法
     */
    @Pointcut("execution(* com.zy.aiIntelligent.domain..controller..*.*(..)) && " +
            "(@annotation(org.springframework.web.bind.annotation.PostMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.PutMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.DeleteMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.RequestMapping))")
    public void controllerPointcut() {
    }

    @Around("controllerPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return joinPoint.proceed();
        }

        HttpServletRequest request = attributes.getRequest();
        String method = request.getMethod();

        if (!isWriteOperation(method)) {
            return joinPoint.proceed();
        }

        OperationLog operationLog = new OperationLog();
        operationLog.setRequestMethod(method);
        operationLog.setRequestUrl(request.getRequestURI());
        operationLog.setIpAddress(getIpAddress(request));
        operationLog.setUserAgent(request.getHeader("User-Agent"));
        operationLog.setOperationType(OperationType.fromMethod(method).getCode());

        try {
            if (StpUtil.isLogin()) {
                Long userId = StpUtil.getLoginIdAsLong();
                operationLog.setUserId(userId);
                String username = (String) StpUtil.getSession().get("username");
                if (username == null || username.isEmpty()) {
                    username = "User-" + userId;
                }
                operationLog.setUsername(username);
            }
        } catch (Exception ignored) {
        }

        Object[] args = joinPoint.getArgs();
        String requestParams = Arrays.stream(args)
                .filter(arg -> !(arg instanceof HttpServletRequest) &&
                             !(arg instanceof jakarta.servlet.http.HttpServletResponse))
                .map(arg -> {
                    try {
                        return sensitiveUtil.desensitize(objectMapper.writeValueAsString(arg));
                    } catch (Exception e) {
                        return arg.toString();
                    }
                })
                .collect(Collectors.joining(", "));
        operationLog.setRequestParams(requestParams);
        operationLog.setModule(extractModuleName(request.getRequestURI()));

        Object result = null;
        String resultJson = null;

        try {
            result = joinPoint.proceed();
            operationLog.setStatus(1);
            try {
                resultJson = objectMapper.writeValueAsString(result);
            } catch (Exception e) {
                resultJson = result != null ? result.toString() : "null";
            }
        } catch (Exception e) {
            operationLog.setStatus(0);
            operationLog.setErrorMsg(e.getMessage());
            throw e;
        } finally {
            operationLog.setExecuteTime(System.currentTimeMillis() - startTime);
            operationLog.setResponseData(sensitiveUtil.desensitize(resultJson));
            operationLogService.saveAsync(operationLog);
        }

        return result;
    }

    /**
     * 判断是否为写操作
     */
    private boolean isWriteOperation(String method) {
        return "POST".equalsIgnoreCase(method) ||
               "PUT".equalsIgnoreCase(method) ||
               "DELETE".equalsIgnoreCase(method) ||
               "PATCH".equalsIgnoreCase(method);
    }

    /**
     * 提取模块名
     */
    private String extractModuleName(String uri) {
        String[] parts = uri.split("/");
        if (parts.length > 2) {
            return parts[2];
        }
        return "unknown";
    }

    /**
     * 获取IP地址
     */
    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
