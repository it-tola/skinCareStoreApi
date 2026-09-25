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
import com.tola.rupp.kh.store.SkinCareStore.dto.response.PayWayQrPurchaseResponse;
import com.tola.rupp.kh.store.SkinCareStore.service.PayWayPaymentService;
import com.tola.rupp.kh.store.SkinCareStore.util.PayWayHashUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class PayWayPaymentServiceImpl implements PayWayPaymentService {

    private final PayWayClient payWayClient;
    private final AbaPaywayProperties properties;
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    private static final DateTimeFormatter UTC_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss").withZone(ZoneOffset.UTC);

    @Override
    @Transactional
    public PayWayPurchaseResponse createPurchase(PayWayPurchaseRequest request) {

        Order order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + request.orderId()));

        // Pull verified amount directly from Order entity if available, fallback to request
        BigDecimal amount = (order.getTotalAmount() != null) ? order.getTotalAmount() : request.amount();
        String amountStr = amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
        String currency = request.currency().toUpperCase();

        String tranId = generateTransactionId();
        // Mandatory UTC timestamp for PayWay
        String reqTime = UTC_FORMATTER.format(Instant.now());

        // Base64 encode required fields
        String returnUrlEncoded = encodeBase64(properties.returnUrl());
        String customFieldsEncoded = encodeBase64("{\"order_id\":\"" + request.orderId() + "\"}");

        String firstname = Objects.toString(request.firstName(), "");
        String lastname = Objects.toString(request.lastName(), "");
        String email = Objects.toString(request.email(), "");
        String phone = Objects.toString(request.phone(), "");
        String cancelUrl = Objects.toString(properties.cancelUrl(), "");
        String continueSuccessUrl = Objects.toString(properties.continueSuccessUrl(), "");
        String type = "purchase";
        String paymentOption = "abapay_khqr"; // "abapay_khqr", "cards", or empty string

        // Empty optional fields required by hash sequence contract
        String items = "";
        String shipping = "";
        String returnDeeplink = "";
        String returnParams = "";
        String payout = "";
        String lifetime = "30";
        String additionalParams = "";
        String googlePayToken = "";
        String skipSuccessPage = "0";

        // Build exact PayWay v1 HMAC-SHA512 hash data
        String hashData = buildPurchaseHashData(
                reqTime, properties.merchantId(), tranId, amountStr, items, shipping,
                firstname, lastname, email, phone, type, paymentOption,
                returnUrlEncoded, cancelUrl, continueSuccessUrl, returnDeeplink,
                currency, customFieldsEncoded, returnParams, payout, lifetime,
                additionalParams, googlePayToken, skipSuccessPage
        );

        String hash = PayWayHashUtil.hmacSha512(hashData, properties.apiKey());

        // Construct multipart form data
        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        form.add("req_time", reqTime);
        form.add("merchant_id", properties.merchantId());
        form.add("tran_id", tranId);
        form.add("amount", amountStr);
        form.add("currency", currency);
        form.add("type", type);
        form.add("payment_option", paymentOption);
        form.add("firstname", firstname);
        form.add("lastname", lastname);
        form.add("email", email);
        form.add("phone", phone);
        form.add("return_url", returnUrlEncoded);
        form.add("cancel_url", cancelUrl);
        form.add("continue_success_url", continueSuccessUrl);
        form.add("custom_fields", customFieldsEncoded);
        form.add("lifetime", lifetime);
        form.add("skip_success_page", skipSuccessPage);
        form.add("hash", hash);

        // Execute PayWay call (receives hosted HTML)
        String checkoutHtml = payWayClient.purchase(form);

        // Save Pending Payment
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setGatewayTransactionId(tranId);
        payment.setAmount(amount);
        payment.setCurrency(currency);
        payment.setStatus(PaymentStatus.PENDING);
        paymentRepository.save(payment);

        return new PayWayPurchaseResponse(request.orderId(), tranId, checkoutHtml);
    }

    /**
     * Exact concatenation sequence required by PayWay Purchase API v1
     */
    private String buildPurchaseHashData(
            String reqTime, String merchantId, String tranId, String amount, String items,
            String shipping, String firstname, String lastname, String email, String phone,
            String type, String paymentOption, String returnUrl, String cancelUrl,
            String continueSuccessUrl, String returnDeeplink, String currency, String customFields,
            String returnParams, String payout, String lifetime, String additionalParams,
            String googlePayToken, String skipSuccessPage
    ) {
        return reqTime
                + merchantId
                + tranId
                + amount
                + items
                + shipping
                + firstname
                + lastname
                + email
                + phone
                + type
                + paymentOption
                + returnUrl
                + cancelUrl
                + continueSuccessUrl
                + returnDeeplink
                + currency
                + customFields
                + returnParams
                + payout
                + lifetime
                + additionalParams
                + googlePayToken
                + skipSuccessPage;
    }

    private String encodeBase64(String value) {
        if (value == null || value.isBlank()) return "";
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private String generateTransactionId() {
        String timestamp = UTC_FORMATTER.format(Instant.now()).substring(2); // YYMMDDHHmmss
        String random = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 999999));
        String result = timestamp + random;
        return result.substring(0, Math.min(result.length(), 20));
    }

    @Transactional
    @Override
    public void handleCallback(PayWayCallbackRequest request, Map<String, Object> rawBody, String signature) {
        // 1. Signature check
        String expectedSignature = PayWayHashUtil.callbackSignature(rawBody, properties.apiKey());
        if (!PayWayHashUtil.secureEquals(expectedSignature, signature)) {
            throw new SecurityException("Invalid PayWay callback signature");
        }

        // 2. Fetch payment
        Payment payment = paymentRepository
                .findByGatewayTransactionId(request.tranId())
                .orElseThrow(() -> new IllegalArgumentException("Payment not found for tran_id: " + request.tranId()));

        if (payment.getStatus() == PaymentStatus.PAID) {
            return; // Idempotent exit
        }

        if (!"0".equals(request.status())) {
            payment.setStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);
            return;
        }

        verifyCurrency(payment, request.paymentCurrency());

        // 3. Check transaction directly with PayWay
        PayWayCheckTransactionResponse checkResponse = checkTransaction(request.tranId());
        if (checkResponse.data() == null) {
            throw new IllegalStateException("PayWay check transaction returned no data");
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

        verifyCurrency(payment, checkResponse.data().paymentCurrency());

        // 4. Mark successful
        payment.setStatus(PaymentStatus.PAID);
        payment.setTransactionReference(request.bankRef());
        payment.setPaidAt(LocalDateTime.now());
        paymentRepository.save(payment);

        Order order = payment.getOrder();
        // Update order status here if desired
        orderRepository.save(order);
    }

    private void verifyCurrency(Payment payment, String currency) {
        if (!payment.getCurrency().equalsIgnoreCase(currency)) {
            throw new IllegalStateException("PayWay payment currency mismatch");
        }
    }

    @Override
    public PayWayCheckTransactionResponse checkTransaction(String tranId) {
        String reqTime = UTC_FORMATTER.format(Instant.now());
        String hashData = reqTime + properties.merchantId() + tranId;
        String hash = PayWayHashUtil.hmacSha512(hashData, properties.apiKey());

        return payWayClient.checkTransaction(reqTime, properties.merchantId(), tranId, hash);
    }

    @Override
    @Transactional
    public void cancelPayment(UUID orderId) {
        Payment payment = paymentRepository
                .findByOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found for order: " + orderId));
        payment.setStatus(PaymentStatus.CANCELLED);
        paymentRepository.save(payment);
    }

    @Override
    @Transactional
    public PayWayQrPurchaseResponse createQrPurchase(PayWayPurchaseRequest request) {

        Order order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + request.orderId()));

        BigDecimal amount = (order.getTotalAmount() != null) ? order.getTotalAmount() : request.amount();
        String amountStr = amount.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
        String currency = request.currency().toUpperCase();

        String tranId = generateTransactionId();
        String reqTime = UTC_FORMATTER.format(java.time.Instant.now());

        // Key parameter to return QR payload JSON instead of hosted checkout HTML
        String paymentOption = "abapay_khqr_deeplink";

        String returnUrlEncoded = encodeBase64(properties.returnUrl());
        String customFieldsEncoded = encodeBase64("{\"order_id\":\"" + request.orderId() + "\"}");

        String firstname = java.util.Objects.toString(request.firstName(), "");
        String lastname = java.util.Objects.toString(request.lastName(), "");
        String email = java.util.Objects.toString(request.email(), "");
        String phone = java.util.Objects.toString(request.phone(), "");
        String cancelUrl = java.util.Objects.toString(properties.cancelUrl(), "");
        String continueSuccessUrl = java.util.Objects.toString(properties.continueSuccessUrl(), "");
        String type = "purchase";

        // Optional parameters required for hash sequence
        String items = "";
        String shipping = "";
        String returnDeeplink = "";
        String returnParams = "";
        String payout = "";
        String lifetime = "15";
        String additionalParams = "";
        String googlePayToken = "";
        String skipSuccessPage = "0";

        // Build exact hash data
        String hashData = buildPurchaseHashData(
                reqTime, properties.merchantId(), tranId, amountStr, items, shipping,
                firstname, lastname, email, phone, type, paymentOption,
                returnUrlEncoded, cancelUrl, continueSuccessUrl, returnDeeplink,
                currency, customFieldsEncoded, returnParams, payout, lifetime,
                additionalParams, googlePayToken, skipSuccessPage
        );

        String hash = PayWayHashUtil.hmacSha512(hashData, properties.apiKey());

        // Build multipart/form-data
        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        form.add("req_time", reqTime);
        form.add("merchant_id", properties.merchantId());
        form.add("tran_id", tranId);
        form.add("amount", amountStr);
        form.add("currency", currency);
        form.add("type", type);
        form.add("payment_option", paymentOption);
        form.add("firstname", firstname);
        form.add("lastname", lastname);
        form.add("email", email);
        form.add("phone", phone);
        form.add("return_url", returnUrlEncoded);
        form.add("cancel_url", cancelUrl);
        form.add("continue_success_url", continueSuccessUrl);
        form.add("custom_fields", customFieldsEncoded);
        form.add("lifetime", lifetime);
        form.add("skip_success_page", skipSuccessPage);
        form.add("hash", hash);

        // Call client
        PayWayQrPurchaseResponse rawResponse = payWayClient.purchaseQr(form);

        // Save PENDING payment record
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setGatewayTransactionId(tranId);
        payment.setAmount(amount);
        payment.setCurrency(currency);
        payment.setStatus(PaymentStatus.PENDING);
        paymentRepository.save(payment);

        return new PayWayQrPurchaseResponse(
                request.orderId(),
                tranId,
                rawResponse.qrString(),
                rawResponse.abapayDeeplink(),
                rawResponse.checkoutQrUrl(),
                rawResponse.status()
        );
    }
}