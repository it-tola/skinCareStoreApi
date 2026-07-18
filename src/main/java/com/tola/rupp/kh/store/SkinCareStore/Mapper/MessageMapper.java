//package com.tola.rupp.kh.store.SkinCareStore.Mapper;
//
//import com.tola.rupp.kh.store.SkinCareStore.common.entity.Message;
//import com.tola.rupp.kh.store.SkinCareStore.dto.MessageResponse;
//import org.mapstruct.Mapper;
//import org.mapstruct.Mapping;
//
//@Mapper(componentModel = "spring")
//public interface MessageMapper {
//
//    @Mapping(target = "senderId", source = "sender.id")
//    @Mapping(target = "senderName",
//            expression = "java(message.getSender().getFirstName() + \" \" + message.getSender().getLastName())")
//    MessageResponse toResponse(Message message);
//
//}