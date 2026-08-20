package com.tola.rupp.kh.store.SkinCareStore.Repository;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.ProductReviewHelpfulVote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ProductReviewHelpfulVoteRepository extends JpaRepository<ProductReviewHelpfulVote, UUID> {

    long countByReview_IdAndHelpfulTrue(UUID reviewId);

    boolean existsByReview_IdAndUser_Id(UUID reviewId, UUID userId);
}