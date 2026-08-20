package com.tola.rupp.kh.store.SkinCareStore.dto.response;

import java.time.LocalDate;
import java.util.UUID;

public record ReviewResponse(
        UUID id,
        UUID productId,
        String userDisplayName,
        Short rating,
        String comment,
        boolean verifiedPurchase,
        long helpfulCount,
        LocalDate createdAt
) {}