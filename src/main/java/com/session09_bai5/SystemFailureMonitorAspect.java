package com.session09_bai5;

import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Aspect
@Component
public class SystemFailureMonitorAspect {

    private static final Logger logger = LoggerFactory.getLogger(SystemFailureMonitorAspect.class);

    @AfterThrowing(
            pointcut = "execution(* com.session09_bai5.OrderService.*(..))",
            throwing = "ex"
    )
    public void handleOrderServiceException(Exception ex) {
        try {
            MDC.put("requestId", UUID.randomUUID().toString());
            logger.error("SystemFailureMonitor caught exception: {}", ex.getMessage(), ex);
        } finally {
            MDC.clear();
        }
    }
}
