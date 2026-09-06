package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.dto.ProductRatingSummary;
import com.tola.rupp.kh.store.SkinCareStore.dto.request.ReviewCreateRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.ReviewResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface ProductReviewService {

    ReviewResponse createOrUpdateReview(UUID userId, ReviewCreateRequest request);

    Page<ReviewResponse> getReviewsForProduct(UUID productId, Pageable pageable);

    ProductRatingSummary getRatingSummary(UUID productId);

    void voteHelpful(UUID reviewId, UUID userId, boolean helpful);

}