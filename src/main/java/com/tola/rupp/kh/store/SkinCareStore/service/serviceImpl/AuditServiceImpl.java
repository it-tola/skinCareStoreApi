package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.tola.rupp.kh.store.SkinCareStore.Repository.AuditRepository;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.AuditLog;
import com.tola.rupp.kh.store.SkinCareStore.common.enums.AuditActions;
import com.tola.rupp.kh.store.SkinCareStore.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditServiceImpl {
    private final AuditRepository auditRepository;
    private final ObjectMapper objectMapper;
    private final SecurityUtil securityUtil;
//    public void save(AuditActions auditActions, String module, String description, Object oldData, Object newData, Object result,UUID userId) {
//        try{
//            AuditLog auditLog = AuditLog
//                    .builder()
//                    .userName(securityUtil.getUsername())
//                    .auditActions(auditActions)
//                    .module(module)
//                    .description(description)
//                    .entityId(extractEntityId(result))
//                    .userId(userId)
//                    .newData(toJson(newData))
//                    .oldData(toJson(oldData))
//                    .createdAt(LocalDateTime.now())
//                    .build();
//
//            auditRepository.save(auditLog);
//        }catch (Exception e){
//            log.error("Error saving audit log", e);
//        }
//    }

    public void save(AuditActions auditActions, String module, String description, Object oldData, Object newData, Object result) {
        try {
            UUID userId = securityUtil.getUserId();
            UUID entityId = extractEntityId(result);

            if (userId == null && "AUTH".equals(module)) {
                userId = entityId;
            }

            AuditLog auditLog = AuditLog.builder()
                    .userName(securityUtil.getUsername())
                    .userId(userId)
                    .auditActions(auditActions)
                    .module(module)
                    .description(description)
                    .entityId(entityId)
                    .newData(toJson(newData))
                    .oldData(toJson(oldData))
                    .createdAt(LocalDateTime.now())
                    .build();
            auditRepository.save(auditLog);
        } catch (Exception e) {
            log.error("Error saving audit log", e);
        }
    }

    private String toJson(Object data) throws Exception {
        return data == null ? null : objectMapper.writeValueAsString(data);
    }

    private UUID extractEntityId(Object result) {
        if (result == null) {
            return null;
        }
        if (result instanceof UUID uuid) {
            return uuid;
        }
        try {
            Method getId = result.getClass().getMethod("getId");
            Object id = getId.invoke(result);
            return id instanceof UUID uuid ? uuid : null;
        } catch (Exception ignored) {
            return null;
        }
    }
}
