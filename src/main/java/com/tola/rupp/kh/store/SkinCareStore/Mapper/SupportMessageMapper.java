package com.tola.rupp.kh.store.SkinCareStore.Mapper;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.SupportMessage;
import com.tola.rupp.kh.store.SkinCareStore.dto.SupportMessageResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SupportMessageMapper {

    @Mapping(target = "conversationId", source = "conversation.conversationId")
    @Mapping(target = "senderId", source = "sender.id")
    @Mapping(target = "isRead",source = "isRead")
    @Mapping(target = "senderName", expression =
            "java(message.getSender().getFirstName() + \" \" + message.getSender().getLastName())")
    @Mapping(target = "senderIsAdmin", expression =
            "java(message.getSender().getRole().name().equals(\"ROLE_ADMIN\"))")
    SupportMessageResponse toResponse(SupportMessage message);
}