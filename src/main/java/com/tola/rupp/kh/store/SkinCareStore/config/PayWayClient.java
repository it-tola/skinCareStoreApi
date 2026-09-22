package com.tola.rupp.kh.store.SkinCareStore.config;


import com.tola.rupp.kh.store.SkinCareStore.config.property.AbaPaywayProperties;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.PayWayCheckTransactionResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class PayWayClient {

    private final RestClient restClient;

    public PayWayClient(AbaPaywayProperties properties) {
        this.restClient = RestClient.builder()          // no injected builder
                .baseUrl(properties.baseUrl())
                .build();
    }

    // Returns HTML. Use only for abapay_khqr_deeplink (JSON) or testing. See note below.
    public String purchase(MultiValueMap<String, String> form) {
        return restClient.post()
                .uri("/api/payment-gateway/v1/payments/purchase")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(form)
                .retrieve()
                .body(String.class);
    }

    public PayWayCheckTransactionResponse checkTransaction(
            String reqTime, String merchantId, String tranId, String hash) {

        Map<String, String> body = Map.of(
                "req_time", reqTime,
                "merchant_id", merchantId,
                "tran_id", tranId,
                "hash", hash);

        return restClient.post()
                .uri("/api/payment-gateway/v1/payments/check-transaction-2")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(PayWayCheckTransactionResponse.class);
    }
}