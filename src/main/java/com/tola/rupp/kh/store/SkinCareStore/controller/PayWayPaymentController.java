package com.tola.rupp.kh.store.SkinCareStore.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tola.rupp.kh.store.SkinCareStore.data.SingleResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.request.PayWayCallbackRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.request.PayWayPurchaseRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.PayWayCheckTransactionResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.PayWayPurchaseResponse;
import com.tola.rupp.kh.store.SkinCareStore.service.PayWayPaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/payments/payway")
@RequiredArgsConstructor
public class PayWayPaymentController {

    private final PayWayPaymentService service;
    private final ObjectMapper objectMapper;
    /**
     * Create PayWay payment
     * <p>
     * POST /api/v1/payments/payway/purchase
     */
    @PostMapping("/purchase")
    public ResponseEntity<SingleResponse<PayWayPurchaseResponse>> purchase(@Valid @RequestBody PayWayPurchaseRequest request) {
        PayWayPurchaseResponse response = service.createPurchase(request);
        return ResponseEntity.ok(
                SingleResponse.success(
                        "Successfully created PayWay payment",
                        response
                )
        );
    }

    /**
     * PayWay callback
     * <p>
     * POST /api/v1/payments/payway/callback
     * <p>
     * IMPORTANT:
     * This endpoint must be public because PayWay calls it.
     */
    @PostMapping(value = "/callback", consumes = "application/json")
    public ResponseEntity<Void> callback(@RequestBody String rawBody, @RequestHeader(value = "X-PAYWAY-HMAC-SHA512", required = false) String signature) {
        try {
            Map<String, Object> rawFields = objectMapper.readValue(rawBody, new TypeReference<Map<String, Object>>() {});
            PayWayCallbackRequest request = objectMapper.readValue(rawBody, PayWayCallbackRequest.class);
            service.handleCallback(
                    request,
                    rawFields,
                    signature
            );

            return ResponseEntity.ok().build();

        } catch (Exception e) {

            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Check PayWay transaction
     * <p>
     * GET /api/v1/payments/payway/check/{tranId}
     */
    @GetMapping("/check/{tranId}")
    public ResponseEntity<SingleResponse<PayWayCheckTransactionResponse>> checkTransaction(@PathVariable String tranId) {

        PayWayCheckTransactionResponse response = service.checkTransaction(tranId);

        return ResponseEntity.ok(
                SingleResponse.success(
                        "Successfully checked PayWay transaction",
                        response
                )
        );
    }
}