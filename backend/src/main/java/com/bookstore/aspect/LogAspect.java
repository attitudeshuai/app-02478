package com.bookstore.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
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

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class LogAspect {

    private final ObjectMapper objectMapper;

    @Pointcut("execution(* com.bookstore.controller..*.*(..))")
    public void controllerPointcut() {}

    @Around("controllerPointcut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long startTime = System.currentTimeMillis();
        
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes != null ? attributes.getRequest() : null;
        
        String method = request != null ? request.getMethod() : "UNKNOWN";
        String uri = request != null ? request.getRequestURI() : "UNKNOWN";
        String className = point.getTarget().getClass().getSimpleName();
        String methodName = point.getSignature().getName();
        
        log.info("请求开始 => {} {} | {}.{}", method, uri, className, methodName);
        
        Object result;
        try {
            result = point.proceed();
        } catch (Throwable e) {
            log.error("请求异常 => {} {} | 耗时: {}ms | 异常: {}", 
                    method, uri, System.currentTimeMillis() - startTime, e.getMessage());
            throw e;
        }
        
        long costTime = System.currentTimeMillis() - startTime;
        log.info("请求结束 => {} {} | 耗时: {}ms", method, uri, costTime);
        
        return result;
    }
}
