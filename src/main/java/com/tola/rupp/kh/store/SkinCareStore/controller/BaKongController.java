package com.tola.rupp.kh.store.SkinCareStore.controller;

import com.tola.rupp.kh.store.SkinCareStore.dto.request.CheckoutRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.CheckoutResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.PaymentStatusResponse;
import com.tola.rupp.kh.store.SkinCareStore.security.ratelimit.RateLimit;
import com.tola.rupp.kh.store.SkinCareStore.dto.BaKongDto;
import com.tola.rupp.kh.store.SkinCareStore.service.BaKongService;
import com.tola.rupp.kh.store.SkinCareStore.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/krqr")
@RequiredArgsConstructor
public class BaKongController {

    private final BaKongService baKongService;
    private final PaymentService paymentService;

    @PostMapping("/generateQrcode")
    @RateLimit(capacity = 10, refillTokens = 10, refillSeconds = 3600, keyType = RateLimit.KeyType.USER)
    public ResponseEntity<?> generateQrcode(@RequestBody BaKongDto dto) {
        return ResponseEntity.ok(baKongService.generateQrCode(dto));
    }

    @PostMapping("/checkPayment")
    public ResponseEntity<?> checkPayment(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(
                baKongService.checkPayment(body.get("md5"))
        );
    }

    /** Browser -> backend: get signed fields for the PayWay form. */
    @PostMapping("payway/checkout")
    public CheckoutResponse checkout(@Valid @RequestBody CheckoutRequest request) {
        return paymentService.createCheckout(request);
    }

    /** PayWay -> backend: payment result. Must be public + whitelisted in your merchant profile. */
    @PostMapping("payway/callback")
    public ResponseEntity<String> callback(
            @RequestBody String rawBody,
            @RequestHeader(value = "X-PayWay-HMAC-SHA512", required = false) String signature) {

        return paymentService.handleCallback(rawBody, signature)
                ? ResponseEntity.ok("OK")
                : ResponseEntity.status(401).body("Invalid signature");
    }

    /** Browser -> backend: poll payment status (e.g. from your success page). */
    @GetMapping("payway/status/{tranId}")
    public PaymentStatusResponse status(@PathVariable String tranId) {
        return paymentService.getStatus(tranId);
    }
}
