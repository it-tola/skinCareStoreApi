    package com.tola.rupp.kh.store.SkinCareStore.dto.response;

    import java.util.UUID;

    public record PayWayPurchaseResponse(
            UUID orderId,
            String tranId,
            String checkoutHtml
    ) {
    }
