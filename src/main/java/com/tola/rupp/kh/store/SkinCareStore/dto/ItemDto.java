package com.tola.rupp.kh.store.SkinCareStore.dto;

import java.math.BigDecimal;

/** Description-only line item. PayWay does not use it for price calculation. */
public record ItemDto(
        String name,
        int quantity,
        BigDecimal price) {
}