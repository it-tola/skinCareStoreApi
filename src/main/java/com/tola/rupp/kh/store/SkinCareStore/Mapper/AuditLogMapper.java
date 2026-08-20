package com.tola.rupp.kh.store.SkinCareStore.Mapper;


import com.tola.rupp.kh.store.SkinCareStore.common.entity.AuditLog;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.AuditLogResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AuditLogMapper {

    AuditLogMapper INSTANCE = Mappers.getMapper(AuditLogMapper.class);

    AuditLogResponseDto toDto(AuditLog entity);

    List<AuditLogResponseDto> toDtoList(List<AuditLog> entities);
}