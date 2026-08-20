package com.tola.rupp.kh.store.SkinCareStore.Mapper;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.SupportConversation;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.ChatResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SupportConversationMapper {

    @Mapping(target = "requesterId", source = "requester.id")
    @Mapping(target = "requesterName", expression =
            "java(conversation.getRequester().getFirstName() + \" \" + conversation.getRequester().getLastName())")
    @Mapping(target = "assignedAdminId", source = "assignedAdmin.id")
    @Mapping(target = "assignedAdminName", expression =
            "java(conversation.getAssignedAdmin() != null ? conversation.getAssignedAdmin().getFirstName() + \" \" + conversation.getAssignedAdmin().getLastName() : null)")
    ChatResponse.SupportConversationResponse toResponse(SupportConversation conversation);
}