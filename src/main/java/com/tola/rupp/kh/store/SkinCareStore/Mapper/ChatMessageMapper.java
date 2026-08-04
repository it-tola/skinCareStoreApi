package com.tola.rupp.kh.store.SkinCareStore.Mapper;


import com.tola.rupp.kh.store.SkinCareStore.common.entity.ChatMessage;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.ChatSession;
import com.tola.rupp.kh.store.SkinCareStore.dto.ChatDto;
import com.tola.rupp.kh.store.SkinCareStore.dto.ChatSessionDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface ChatMessageMapper {

    ChatDto toDto(ChatMessage entity);

    List<ChatDto> toDtoList(List<ChatMessage> entities);

    @Mapping(target = "userId", source = "user.id")
    ChatSessionDto toSessionDto(ChatSession entity);
}