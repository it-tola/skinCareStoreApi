package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tola.rupp.kh.store.SkinCareStore.dto.ItemDto;
import com.tola.rupp.kh.store.SkinCareStore.dto.request.CheckoutRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.request.PaywayCallbackRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.request.PurchaseRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.CheckTransactionResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.CheckoutResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.PaymentStatusResponse;
import com.tola.rupp.kh.store.SkinCareStore.service.AbaPaywayService;
import com.tola.rupp.kh.store.SkinCareStore.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final AbaPaywayService payway;
    private final ObjectMapper mapper;

    // ------------------------------------------------------------------
    // DEMO ONLY: replace these maps + loadOrder() with your repositories
    // (orders table, and a payment_attempts table holding tran_id -> order_id).
    // ------------------------------------------------------------------
    private record Order(String id, BigDecimal amount, String currency) {
    }

    private final Map<String, String> tranToOrder = new ConcurrentHashMap<>();
    private final Map<String, String> orderStatus = new ConcurrentHashMap<>();

    private Order loadOrder(String orderId) {
        return new Order(orderId, new BigDecimal("0.10"), "USD");   // never trust an amount from the browser
    }

    @Override
    public CheckoutResponse createCheckout(CheckoutRequest request) {
        Order order = loadOrder(request.orderId());

        // New tran_id per attempt: max 20 chars, must be unique.
        String tranId = String.valueOf(System.currentTimeMillis());
        tranToOrder.put(tranId, order.id());
        orderStatus.putIfAbsent(order.id(), "PENDING");

        String returnParams = toJson(Map.of("order_id", order.id()));

        return payway.buildCheckout(new PurchaseRequest(
                tranId,
                order.amount(),
                order.currency(),
                "Sok", "Dara", "sok@example.com", "012345678",   // TODO: take from your customer record
                request.paymentOption(),
                List.of(new ItemDto("Order " + order.id(), 1, order.amount())),
                returnParams));
    }

    @Override
    public boolean handleCallback(String rawBody, String signature) {
        if (!payway.verifyCallbackSignature(rawBody, signature)) {
            log.warn("PayWay callback rejected: invalid or missing signature");
            return false;
        }
        try {
            PaywayCallbackRequest cb = mapper.readValue(rawBody, PaywayCallbackRequest.class);
            log.info("PayWay callback received for tran_id={} status={}", cb.tranId(), cb.status());
            confirmPayment(cb.tranId());
        } catch (Exception e) {
            // Signature was valid, so still answer 200; getStatus() can re-check later.
            log.error("Failed to process PayWay callback: {}", e.getMessage(), e);
        }
        return true;
    }

    @Override
    public PaymentStatusResponse getStatus(String tranId) {
        confirmPayment(tranId);
        String orderId = tranToOrder.get(tranId);
        String status = orderId == null ? "UNKNOWN" : orderStatus.get(orderId);
        return new PaymentStatusResponse(tranId, orderId, status);
    }

    /**
     * Never trust the callback alone: confirm with Check Transaction and compare the amount.
     */
    private void confirmPayment(String tranId) {
        String orderId = tranToOrder.get(tranId);
        if (orderId == null) {                                         // unknown transaction
            log.warn("confirmPayment: unknown tran_id={}", tranId);
            return;
        }

        CheckTransactionResponse res;
        try {
            res = payway.checkTransaction(tranId);
        } catch (Exception e) {
            // PayWay returned an error (e.g. transaction not found yet). Leave the order PENDING.
            log.warn("PayWay check-transaction failed for tran_id={}: {}", tranId, e.getMessage());
            return;
        }
        if (res == null || res.data() == null || res.data().status() == null) {
            log.warn("PayWay check-transaction returned no data for tran_id={}", tranId);
            return;
        }

        CheckTransactionResponse.Data d = res.data();
        boolean approved = "00".equals(d.status().code())
                && Integer.valueOf(0).equals(d.paymentStatusCode())
                && "APPROVED".equals(d.paymentStatus());

        boolean amountOk = approved
                && d.originalAmount() != null
                && d.originalAmount().compareTo(loadOrder(orderId).amount()) == 0;

        if (approved && !amountOk) {
            log.error("Amount mismatch for order {}: PayWay reports {}", orderId, d.originalAmount());
        }

        if (amountOk) {
            // Atomic PENDING -> PAID, so repeated callbacks don't fulfil the order twice.
            if (orderStatus.replace(orderId, "PENDING", "PAID")) {
                log.info("Order {} marked PAID (tran_id={})", orderId, tranId);
                // TODO: fulfil the order, send receipt, etc.
            }
        }
    }

    private String toJson(Object o) {
        try {
            return mapper.writeValueAsString(o);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

}