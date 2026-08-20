package com.tola.rupp.kh.store.SkinCareStore.Repository;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.SupportMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SupportMessageRepository extends JpaRepository<SupportMessage, UUID> {

    List<SupportMessage> findByConversationConversationIdOrderByCreatedAtAsc(UUID conversationId);
}