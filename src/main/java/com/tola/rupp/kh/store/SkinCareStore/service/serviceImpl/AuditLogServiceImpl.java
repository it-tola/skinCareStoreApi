package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.tola.rupp.kh.store.SkinCareStore.Mapper.AuditLogMapper;
import com.tola.rupp.kh.store.SkinCareStore.Repository.AuditRepository;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.AuditLog;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.AuditLogResponseDto;
import com.tola.rupp.kh.store.SkinCareStore.service.AuditLogService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditRepository auditLogRepository;
    private final AuditLogMapper auditLogMapper;

    @Override
    public Page<AuditLogResponseDto> getAll(Pageable pageable) {
        return auditLogRepository.findAll(pageable)
                .map(auditLogMapper::toDto);
    }

    @Override
    public AuditLogResponseDto getById(UUID id) {
        AuditLog auditLog = auditLogRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Audit log not found with id: " + id));
        return auditLogMapper.toDto(auditLog);
    }

    @Override
    public Page<AuditLogResponseDto> getByUserId(UUID userId, Pageable pageable) {
        return auditLogRepository.findByUserId(userId, pageable)
                .map(auditLogMapper::toDto);
    }

    @Override
    public Page<AuditLogResponseDto> getByModule(String module, Pageable pageable) {
        return auditLogRepository.findByModule(module, pageable)
                .map(auditLogMapper::toDto);
    }
}