//package com.tola.rupp.kh.store.SkinCareStore.Repository;
//
//import com.tola.rupp.kh.store.SkinCareStore.common.entity.Message;
//import org.springframework.data.jpa.repository.JpaRepository;
//
//import java.util.List;
//import java.util.UUID;
//
//public interface MessageRepository extends JpaRepository<Message, UUID> {
//
//    List<Message> findByConversationConversationIdOrderByCreatedAtAsc(
//            UUID conversationId
//    );
//
//}