package com.nimbleways.springboilerplate.aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class PerformanceAspect {

    @Value("${app.performance.slow-call-threshold-ms:500}")
    private long slowCallThresholdMs;

    @Pointcut("within(com.nimbleways.springboilerplate.application..*)") 
    public void serviceLayer() {}

    @Around("serviceLayer()")
    public Object warnSlowCalls(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = joinPoint.proceed();
        long elapsed = System.currentTimeMillis() - start;

        if (elapsed > slowCallThresholdMs) {
            Logger log = LoggerFactory.getLogger(joinPoint.getTarget().getClass());
            log.warn("SLOW CALL detected: {}#{} took {}ms (threshold: {}ms)",
                    joinPoint.getSignature().getDeclaringTypeName(),
                    joinPoint.getSignature().getName(),
                    elapsed,
                    slowCallThresholdMs);
        }

        return result;
    }
}
