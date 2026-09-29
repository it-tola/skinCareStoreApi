package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tola.rupp.kh.store.SkinCareStore.Repository.AuditRepository;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.AuditLog;
import com.tola.rupp.kh.store.SkinCareStore.common.enums.AuditActions;
import com.tola.rupp.kh.store.SkinCareStore.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditServiceImpl {
    private final AuditRepository auditRepository;
    private final ObjectMapper objectMapper;
    private final SecurityUtil securityUtil;

    @Transactional(readOnly = true)
    public Page<AuditLog> getMyAuditLogs(Pageable pageable) {
        UUID currentUserId = securityUtil.getUserId();
        if (currentUserId != null) {
            return auditRepository.findByUserIdOrderByCreatedAtDesc(currentUserId, pageable);
        }
        String currentUserName = securityUtil.getUsername();
        if (currentUserName != null && !"SYSTEM".equalsIgnoreCase(currentUserName)) {
            return auditRepository.findByUserNameOrderByCreatedAtDesc(currentUserName, pageable);
        }
        return Page.empty(pageable);
    }

    @Transactional(readOnly = true)
    public Page<AuditLog> getAllAuditLogs(Pageable pageable) {
        return auditRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Transactional(readOnly = true)
    public Page<AuditLog> getAuditLogsByModule(String module, Pageable pageable) {
        return auditRepository.findByModule(module, pageable);
    }

    public void save(AuditActions auditActions, String module, String description, Object oldData, Object newData, Object result) {
        saveWithArgs(auditActions, module, description, oldData, newData, result, null);
    }

    public void saveWithArgs(AuditActions auditActions, String module, String description, Object oldData, Object newData, Object result, Object[] args) {
        try {
            UUID userId = securityUtil.getUserId();
            String userName = securityUtil.getUsername();

            UUID entityId = extractEntityId(result);
            if (entityId == null && args != null) {
                entityId = extractEntityIdFromArgs(args);
            }

            // For Auth/Register/Login actions when SecurityContext is not yet populated
            if (userId == null) {
                if (entityId != null && isAuthModule(module)) {
                    userId = entityId;
                } else if (result != null) {
                    userId = extractUserId(result);
                }
            }

            // If username is SYSTEM, try to extract real username from result or newData
            if ("SYSTEM".equalsIgnoreCase(userName)) {
                String extractedName = extractUserName(result != null ? result : newData);
                if (extractedName != null && !extractedName.isBlank()) {
                    userName = extractedName;
                }
            }

            AuditLog auditLog = AuditLog.builder()
                    .userName(userName)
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

    private boolean isAuthModule(String module) {
        if (module == null) return false;
        String m = module.toUpperCase();
        return m.contains("AUTH") || m.contains("REGISTER") || m.contains("LOGIN") || m.contains("OTP");
    }

    private String toJson(Object data) {
        if (data == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(data);
        } catch (Exception e) {
            log.warn("Could not serialize audit data to JSON: {}", e.getMessage());
            return String.valueOf(data);
        }
    }

    private UUID extractEntityId(Object result) {
        if (result == null) {
            return null;
        }
        if (result instanceof UUID uuid) {
            return uuid;
        }
        if (result instanceof List<?> list && !list.isEmpty()) {
            return extractEntityId(list.get(0));
        }
        try {
            Method getId = result.getClass().getMethod("getId");
            Object id = getId.invoke(result);
            return id instanceof UUID uuid ? uuid : null;
        } catch (Exception ignored) {
        }
        try {
            Method getUserId = result.getClass().getMethod("getUserId");
            Object id = getUserId.invoke(result);
            return id instanceof UUID uuid ? uuid : null;
        } catch (Exception ignored) {
        }
        return null;
    }

    private UUID extractEntityIdFromArgs(Object[] args) {
        if (args == null) return null;
        for (Object arg : args) {
            if (arg instanceof UUID uuid) {
                return uuid;
            }
            UUID extracted = extractEntityId(arg);
            if (extracted != null) {
                return extracted;
            }
        }
        return null;
    }

    private UUID extractUserId(Object data) {
        if (data == null) return null;
        try {
            Method getUserId = data.getClass().getMethod("getUserId");
            Object uid = getUserId.invoke(data);
            if (uid instanceof UUID uuid) return uuid;
        } catch (Exception ignored) {}
        try {
            Method getId = data.getClass().getMethod("getId");
            Object id = getId.invoke(data);
            if (id instanceof UUID uuid) return uuid;
        } catch (Exception ignored) {}
        return null;
    }

    private String extractUserName(Object data) {
        if (data == null) return null;
        if (data instanceof Map<?, ?> map) {
            if (map.containsKey("email")) return String.valueOf(map.get("email"));
            if (map.containsKey("phoneNumber")) return String.valueOf(map.get("phoneNumber"));
            if (map.containsKey("username")) return String.valueOf(map.get("username"));
        }
        try {
            Method getEmail = data.getClass().getMethod("getEmail");
            Object email = getEmail.invoke(data);
            if (email != null) return email.toString();
        } catch (Exception ignored) {}
        try {
            Method getPhoneNumber = data.getClass().getMethod("getPhoneNumber");
            Object phone = getPhoneNumber.invoke(data);
            if (phone != null) return phone.toString();
        } catch (Exception ignored) {}
        try {
            Method getUsername = data.getClass().getMethod("getUsername");
            Object un = getUsername.invoke(data);
            if (un != null) return un.toString();
        } catch (Exception ignored) {}
        return null;
    }
}
