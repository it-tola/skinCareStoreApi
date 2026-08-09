package com.tola.rupp.kh.store.SkinCareStore.dto.response;

import com.tola.rupp.kh.store.SkinCareStore.common.enums.AuditActions;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogResponseDto {
    private UUID id;
    private AuditActions auditActions;
    private UUID userId;
    private String userName;
    private String module;
    private String description;
    private UUID entityId;
    private String newData;
    private String oldData;
    private LocalDateTime createdAt;
}