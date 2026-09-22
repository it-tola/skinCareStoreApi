package com.tola.rupp.kh.store.SkinCareStore.dto.response;

import java.util.Map;

/** Everything the browser needs to POST the form to PayWay. */
public record CheckoutResponse(
        String action,
        Map<String, String> fields) {
}
