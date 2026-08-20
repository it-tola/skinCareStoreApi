package com.tola.rupp.kh.store.SkinCareStore.audit.aspect;

import com.tola.rupp.kh.store.SkinCareStore.audit.annotation.Auditable;
import com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl.AuditServiceImpl;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {
    private final AuditServiceImpl auditService;

    @AfterReturning(value = "@annotation(auditable)", returning = "result")
    public void afterReturning(JoinPoint joinPoint, Auditable auditable, Object result) {
        auditService.save(
                auditable.actions(),
                auditable.module(),
                auditable.description(),
                null,
                result,
                result
        );
    }
}
