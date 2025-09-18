package com.bookstore.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ExecutionTimeLoggerAspect {

    @Around("execution(* com.bookstore.service.*.*(..))")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        Object result = joinPoint.proceed();  // Execute actual method

        long endTime = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().toShortString();

        System.out.println("🔍 Method " + methodName + " executed in " + (endTime - startTime) + " ms");

        return result;
    }
}
