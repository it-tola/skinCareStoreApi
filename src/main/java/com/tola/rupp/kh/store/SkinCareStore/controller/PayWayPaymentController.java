package com.tola.rupp.kh.store.SkinCareStore.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tola.rupp.kh.store.SkinCareStore.data.SingleResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.request.PayWayCallbackRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.request.PayWayPurchaseRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.PayWayCheckTransactionResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.PayWayPurchaseResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.PayWayQrPurchaseResponse;
import com.tola.rupp.kh.store.SkinCareStore.service.PayWayPaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/payments/payway")
@RequiredArgsConstructor
public class PayWayPaymentController {

    private final PayWayPaymentService service;
    private final ObjectMapper objectMapper;

    /**
     * 1.1 Create PayWay KHQR / Deeplink payment
     * POST /payments/payway/purchase/qr
     */
    @PostMapping("/purchase/qr")
    public ResponseEntity<SingleResponse<PayWayQrPurchaseResponse>> purchaseQr(
            @Valid @RequestBody PayWayPurchaseRequest request
    ) {
        log.info("Initiating PayWay QR purchase for orderId: {}", request.orderId());
        PayWayQrPurchaseResponse response = service.createQrPurchase(request);

        return ResponseEntity.ok(
                SingleResponse.success("Successfully generated KHQR code", response)
        );
    }

    /**
     * 1. Create PayWay payment (Initiate Checkout)
     * POST /payments/payway/purchase
     */
    @PostMapping("/purchase")
    public ResponseEntity<SingleResponse<PayWayPurchaseResponse>> purchase(
            @Valid @RequestBody PayWayPurchaseRequest request
    ) {
        log.info("Initiating PayWay purchase for orderId: {}", request.orderId());
        PayWayPurchaseResponse response = service.createPurchase(request);

        return ResponseEntity.ok(
                SingleResponse.success("Successfully created PayWay payment", response)
        );
    }

    /**
     * 2. PayWay Webhook / Instant Payment Notification (IPN)
     * POST /payments/payway/callback
     * <p>
     * MUST be publicly accessible (no JWT/auth filter).
     * Accepts both JSON and Form-UrlEncoded/Multipart formats.
     */
    @PostMapping(
            value = "/callback",
            consumes = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_FORM_URLENCODED_VALUE,
                    MediaType.MULTIPART_FORM_DATA_VALUE
            }
    )
    public ResponseEntity<Map<String, Object>> callback(
            @RequestBody(required = false) String rawBody,
            @RequestParam(required = false) Map<String, String> formParams,
            @RequestHeader(value = "X-PAYWAY-HMAC-SHA512", required = false) String signature
    ) {
        log.info("PayWay callback received. Signature header: {}", signature);

        try {
            Map<String, Object> rawFields;
            PayWayCallbackRequest callbackRequest;

            // Handle whether PayWay posted JSON or standard Form parameters
            if (rawBody != null && !rawBody.isBlank() && rawBody.trim().startsWith("{")) {
                rawFields = objectMapper.readValue(rawBody, new TypeReference<Map<String, Object>>() {});
                callbackRequest = objectMapper.convertValue(rawFields, PayWayCallbackRequest.class);
            } else if (formParams != null && !formParams.isEmpty()) {
                rawFields = new java.util.HashMap<>(formParams);
                callbackRequest = objectMapper.convertValue(rawFields, PayWayCallbackRequest.class);
            } else {
                log.warn("Empty payload received in PayWay callback");
                return ResponseEntity.badRequest().body(Map.of("status", 1, "message", "Empty payload"));
            }

            // Fallback for signature if passed in payload rather than header
            String resolvedSignature = (signature != null && !signature.isBlank())
                    ? signature
                    : (String) rawFields.get("hash");

            service.handleCallback(callbackRequest, rawFields, resolvedSignature);

            // Acknowledge receipt back to PayWay
            return ResponseEntity.ok(Map.of("status", 0, "message", "Callback processed successfully"));

        } catch (SecurityException e) {
            log.error("PayWay signature verification failed: {}", e.getMessage());
            return ResponseEntity.status(403).body(Map.of("status", 1, "message", "Invalid signature"));
        } catch (IllegalArgumentException e) {
            log.error("Resource error processing PayWay callback: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("status", 1, "message", e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error handling PayWay callback", e);
            return ResponseEntity.internalServerError().body(Map.of("status", 1, "message", "Internal server error"));
        }
    }

    /**
     * 3. Check PayWay transaction status
     * GET /payments/payway/check/{tranId}
     */
    @GetMapping("/check/{tranId}")
    public ResponseEntity<SingleResponse<PayWayCheckTransactionResponse>> checkTransaction(
            @PathVariable String tranId
    ) {
        log.info("Checking PayWay transaction status for tranId: {}", tranId);
        PayWayCheckTransactionResponse response = service.checkTransaction(tranId);

        return ResponseEntity.ok(
                SingleResponse.success("Successfully checked PayWay transaction", response)
        );
    }

    /**
     * 4. Cancel payment
     * POST /payments/payway/cancel/{orderId}
     */
    @PostMapping("/cancel/{orderId}")
    public ResponseEntity<SingleResponse<Void>> cancelPayment(@PathVariable UUID orderId) {
        log.info("Cancelling payment for orderId: {}", orderId);
        service.cancelPayment(orderId);

        return ResponseEntity.ok(
                SingleResponse.success("Payment cancelled successfully", null)
        );
    }
}