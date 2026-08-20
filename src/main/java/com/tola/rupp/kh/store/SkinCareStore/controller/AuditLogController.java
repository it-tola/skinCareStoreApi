package com.tola.rupp.kh.store.SkinCareStore.controller;

import com.tola.rupp.kh.store.SkinCareStore.Mapper.AuditLogMapper;
import com.tola.rupp.kh.store.SkinCareStore.data.MultipleResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.AuditLogResponseDto;
import com.tola.rupp.kh.store.SkinCareStore.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("audit-logs")
@RequiredArgsConstructor
public class AuditLogController {

    private final AuditLogService auditLogService;

    @GetMapping
    public ResponseEntity<MultipleResponse<AuditLogResponseDto>> getAll(Pageable pageable) {
        Page<AuditLogResponseDto> all = auditLogService.getAll(pageable);
        return ResponseEntity.ok(MultipleResponse.success("Get Data Successfully", all));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AuditLogResponseDto> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(auditLogService.getById(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<MultipleResponse<AuditLogResponseDto>> getByUserId(@PathVariable UUID userId, Pageable pageable) {
        Page<AuditLogResponseDto> auditByUser = auditLogService.getByUserId(userId, pageable);
        return ResponseEntity.ok(MultipleResponse.success("Audit is retrievd successfully",auditByUser));
    }

    @GetMapping("/module/{module}")
    public ResponseEntity<Page<AuditLogResponseDto>> getByModule(
            @PathVariable String module, Pageable pageable) {
        return ResponseEntity.ok(auditLogService.getByModule(module, pageable));
    }
}