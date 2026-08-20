package com.tola.rupp.kh.store.SkinCareStore.dto;

import java.util.Map;

public record ProductRatingSummary(
        double averageRating,
        long totalReviews,
        Map<Integer, Long> distribution
) {}