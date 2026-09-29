package com.tola.rupp.kh.store.SkinCareStore.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.UUID;

public record PayWayQrPurchaseResponse(

        UUID orderId,

        String tranId,
        
        @JsonProperty("qr_string")
        String qrString,
        
        @JsonProperty("abapay_deeplink")
        String abapayDeeplink,
        
        @JsonProperty("checkout_qr_url")
        String checkoutQrUrl,
        
        @JsonProperty("status")
        Status status
) {
    public record Status(
            String code,
            String message
    ) {}
}