package com.tola.rupp.kh.store.SkinCareStore.dto.request;

import com.tola.rupp.kh.store.SkinCareStore.dto.ItemDto;

import java.math.BigDecimal;
import java.util.List;

/** Internal command passed from PaymentService to PaywayService. */
public record PurchaseRequest(
        String tranId,
        BigDecimal amount,
        String currency,
        String firstName,
        String lastName,
        String email,
        String phone,
        String paymentOption,
        List<ItemDto> items,
        String returnParams) {
}
