package com.tola.rupp.kh.store.SkinCareStore.Repository;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.ChatSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ChatSessionRepository extends JpaRepository<ChatSession, UUID> {

    Optional<ChatSession> findFirstByUser_IdAndIsActiveTrueOrderByCreatedAtDesc(UUID userId);

}