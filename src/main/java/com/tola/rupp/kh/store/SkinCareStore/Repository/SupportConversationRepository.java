package com.tola.rupp.kh.store.SkinCareStore.Repository;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.SupportConversation;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.User;
import com.tola.rupp.kh.store.SkinCareStore.common.enums.SupportStatus;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SupportConversationRepository extends JpaRepository<SupportConversation, UUID> {

    // a requester should only ever have one active (not CLOSED) ticket
    Optional<SupportConversation> findFirstByRequesterIdAndStatusNotOrderByCreatedAtDesc(
            UUID requesterId,SupportStatus excludedStatus);

    // the shared queue every admin can see
    List<SupportConversation> findByStatusOrderByCreatedAtAsc(SupportStatus status);

    // an individual admin's claimed tickets
    List<SupportConversation> findByAssignedAdminIdAndStatusOrderByLastMessageAtDesc(
            UUID adminId, SupportStatus status);

    /**
     * Atomically claims an OPEN, unassigned conversation for the given admin.
     * The WHERE assignedAdmin IS NULL guard means only ONE concurrent caller
     * can ever succeed (returns 1); everyone else gets 0 rows updated and
     * must treat that as "someone else already claimed it".
     */
    @Modifying
    @Transactional
    @Query("""
    UPDATE SupportConversation c
    SET c.assignedAdmin = :admin,
        c.status = :status,
        c.claimedAt = :claimedAt
    WHERE c.conversationId = :conversationId
    AND c.assignedAdmin IS NULL
""")
    int tryClaim(
            @Param("conversationId") UUID conversationId,
            @Param("admin") User admin,
            @Param("status") SupportStatus status,
            @Param("claimedAt") LocalDateTime claimedAt
    );
}