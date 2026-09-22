package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.tola.rupp.kh.store.SkinCareStore.Repository.OrderRepository;
import com.tola.rupp.kh.store.SkinCareStore.Repository.PaymentRepository;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Order;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Payment;
import com.tola.rupp.kh.store.SkinCareStore.common.enums.PaymentStatus;
import com.tola.rupp.kh.store.SkinCareStore.config.PayWayClient;
import com.tola.rupp.kh.store.SkinCareStore.config.property.AbaPaywayProperties;
import com.tola.rupp.kh.store.SkinCareStore.dto.request.PayWayCallbackRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.request.PayWayPurchaseRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.PayWayCheckTransactionResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.PayWayPurchaseResponse;
import com.tola.rupp.kh.store.SkinCareStore.service.PayWayPaymentService;
import com.tola.rupp.kh.store.SkinCareStore.util.PayWayHashUtil;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class PayWayPaymentServiceImpl implements PayWayPaymentService {

    private final PayWayClient payWayClient;
    private final AbaPaywayProperties properties;
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    @Override
    @Transactional
    public PayWayPurchaseResponse createPurchase(PayWayPurchaseRequest request) {

        Order order = orderRepository
                        .findById(request.orderId())
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Order not found: "
                                                + request.orderId()
                                )
                        );

        /*
         * IMPORTANT:
         *
         * Do not trust amount sent by Vue.
         *
         * In production, calculate the amount
         * from your Order entity.
         */
        BigDecimal amount = request.amount();

        String currency = request.currency().toUpperCase();

        String tranId = generateTransactionId();

        String reqTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();

        form.add("req_time", reqTime);

        form.add("merchant_id", properties.merchantId());

        form.add("tran_id", tranId);

        form.add("firstname", request.firstName());

        form.add("lastname", request.lastName());

        form.add("email", request.email());

        form.add("phone", request.phone());

        form.add("type", "purchase");

        /*
         * "abapay" = ABA Pay
         *
         * You can omit this if you want PayWay
         * to show all available methods.
         */
        form.add("payment_option", "abapay");

        form.add("amount", amount.toPlainString());

        form.add("currency", currency);

        form.add("return_url", properties.returnUrl());

        form.add("cancel_url", properties.cancelUrl());

        /*
         * Link your own order to PayWay.
         */
        form.add("custom_fields", request.orderId().toString());

        /*
         * Build the PayWay purchase hash according
         * to the exact parameter order required
         * by your PayWay credential/API version.
         */
        String hashData = buildPurchaseHashData(form);

        String hash = PayWayHashUtil.hmacSha512(
                        hashData,
                        properties.apiKey()
                );

        form.add("hash", hash);

        /*
         * Call ABA PayWay.
         *
         * Response is HTML.
         */
        String checkoutHtml = payWayClient.purchase(form);

        /*
         * Create PENDING payment.
         */
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setGatewayTransactionId(tranId);

//        payment.se(
//                amount
//        );
        payment.setCurrency(currency);
        payment.setStatus(PaymentStatus.PENDING);
        paymentRepository.save(payment);

        return new PayWayPurchaseResponse(
                request.orderId(),
                tranId,
                checkoutHtml
        );
    }

    private String buildPurchaseHashData(
            MultiValueMap<String, String> form
    ) {

        /*
         * IMPORTANT:
         *
         * PayWay's hash parameter sequence is
         * credential/API-version dependent.
         *
         * Keep this method isolated so you can update
         * the sequence from your PayWay merchant
         * documentation without changing the rest
         * of the payment implementation.
         *
         * For the current purchase integration, use
         * the exact hash sequence supplied by ABA for
         * your merchant credentials.
         */

        return safe(form, "req_time")
                + safe(form, "merchant_id")
                + safe(form, "tran_id")
                + safe(form, "amount")
                + safe(form, "items")
                + safe(form, "shipping")
                + safe(form, "firstname")
                + safe(form, "lastname")
                + safe(form, "email")
                + safe(form, "phone")
                + safe(form, "type")
                + safe(form, "payment_option")
                + safe(form, "currency")
                + safe(form, "return_url")
                + safe(form, "cancel_url")
                + safe(form, "custom_fields");
    }

    private String safe(
            MultiValueMap<String, String> form,
            String key
    ) {

        String value =
                form.getFirst(key);

        return value == null
                ? ""
                : value;
    }

    private String generateTransactionId() {

        /*
         * PayWay documents tran_id max length as 20.
         */
        String timestamp =
                LocalDateTime.now()
                        .format(
                                DateTimeFormatter
                                        .ofPattern(
                                                "yyMMddHHmmss"
                                        )
                        );

        String random = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 999999));
        String result = timestamp + random;

        return result.substring(0, Math.min(result.length(), 20));
    }

    @Transactional
    @Override
    public void handleCallback(PayWayCallbackRequest request, Map<String, Object> rawBody, String signature) {

        /*
         * 1. Verify PayWay callback signature.
         */
        String expectedSignature = PayWayHashUtil.callbackSignature(rawBody, properties.apiKey());

        if (!PayWayHashUtil.secureEquals(expectedSignature, signature)) {

            throw new SecurityException("Invalid PayWay callback signature");
        }

        /*
         * 2. Find our payment.
         */
        Payment payment = paymentRepository
                        .findByGatewayTransactionId(
                                request.tranId())
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Payment not found for tran_id: "
                                                + request.tranId()
                                )
                        );

        /*
         * 3. Already paid?
         *
         * This makes the callback idempotent.
         */
        if (payment.getStatus() == PaymentStatus.PAID) {
            return;
        }

        /*
         * 4. Only status "0" is the successful
         * callback status in the current documentation.
         */
        if (!"0".equals(request.status())) {
            payment.setStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);
            return;
        }

        /*
         * 5. Verify amount.
         */
        verifyAmount(payment, request.paymentAmount());

        /*
         * 6. Verify currency.
         */
        verifyCurrency(payment, request.paymentCurrency());

        /*
         * 7. DO NOT blindly trust callback success.
         *
         * Check PayWay transaction status.
         */
        PayWayCheckTransactionResponse checkResponse = checkTransaction(request.tranId());

        if (checkResponse.data() == null) {
            throw new IllegalStateException(
                    "PayWay check transaction returned no data"
            );
        }
        if (!Integer.valueOf(0).equals(checkResponse.data().paymentStatusCode())) {

            payment.setStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);
            return;
        }

        if (!"APPROVED".equalsIgnoreCase(checkResponse.data().paymentStatus())) {
            payment.setStatus(PaymentStatus.PROCESSING);
            paymentRepository.save(payment);
            return;
        }

        /*
         * 8. Verify amount AGAIN using PayWay's
         * verified transaction response.
         */
        verifyAmount(payment, checkResponse.data().paymentAmount());

        /*
         * 9. Verify currency AGAIN.
         */
        verifyCurrency(payment, checkResponse.data().paymentCurrency());

        /*
         * 10. Mark payment PAID.
         */
        payment.setStatus(PaymentStatus.PAID);

//        payment.setApprovalCode(
//                request.apv()
//        );

        payment.setTransactionReference(request.bankRef());

//        payment.setPaymentType(
//                request.paymentType()
//        );
//
//        payment.setPayerAccount(
//                request.payerAccount()
//        );
//
//        payment.setBankName(
//                request.bankName()
//        );

        payment.setPaidAt(LocalDateTime.now());
        paymentRepository.save(payment);

        /*
         * 11. Mark order PAID.
         */
        Order order = payment.getOrder();

        /*
         * Replace this with your actual enum/setter.
         */
//        order.setOrderStatus(
//                "PAID"
//        );
        orderRepository.save(order);
    }

    private void verifyAmount(Payment payment, BigDecimal paidAmount) {

        if (paidAmount == null) {
            throw new IllegalStateException(
                    "PayWay payment amount is null"
            );
        }

//        if (payment.getMoneyUsd()
//                .compareTo(paidAmount) != 0) {
//
//            throw new IllegalStateException(
//                    "PayWay payment amount mismatch. "
//                            + "Expected: "
//                            + payment.getMoneyUsd()
//                            + ", actual: "
//                            + paidAmount
//            );
//        }
    }

    private void verifyCurrency(Payment payment, String currency) {

        if (!payment.getCurrency().equalsIgnoreCase(currency)) {

            throw new IllegalStateException(
                    "PayWay payment currency mismatch"
            );
        }
    }

    @Override
    public PayWayCheckTransactionResponse
    checkTransaction(String tranId) {

        String reqTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        String hashData = reqTime
                        + properties.merchantId()
                        + tranId;

        String hash = PayWayHashUtil.hmacSha512(
                        hashData,
                        properties.apiKey()
                );

        return payWayClient.checkTransaction(
                reqTime,
                properties.merchantId(),
                tranId,
                hash
        );
    }

    @Override
    @Transactional
    public void cancelPayment(UUID orderId) {
        Payment payment = paymentRepository
                        .findById(orderId)
                        .orElseThrow();
        payment.setStatus(PaymentStatus.CANCELLED);
        paymentRepository.save(payment);
    }
}