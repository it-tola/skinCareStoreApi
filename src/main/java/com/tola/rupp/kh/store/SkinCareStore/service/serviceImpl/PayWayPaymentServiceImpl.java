package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.tola.rupp.kh.store.SkinCareStore.Repository.OrderItemDetailRepository;
import com.tola.rupp.kh.store.SkinCareStore.Repository.OrderRepository;
import com.tola.rupp.kh.store.SkinCareStore.Repository.PayMentMethodRepository;
import com.tola.rupp.kh.store.SkinCareStore.Repository.PaymentRepository;
import com.tola.rupp.kh.store.SkinCareStore.Repository.ProductRepository;
import com.tola.rupp.kh.store.SkinCareStore.audit.annotation.Auditable;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Order;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Payment;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.PaymentMethod;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Product;
import com.tola.rupp.kh.store.SkinCareStore.common.enums.AuditActions;
import com.tola.rupp.kh.store.SkinCareStore.common.enums.OrderStatus;
import com.tola.rupp.kh.store.SkinCareStore.common.enums.PaymentStatus;
import com.tola.rupp.kh.store.SkinCareStore.config.PayWayClient;
import com.tola.rupp.kh.store.SkinCareStore.config.property.AbaPaywayProperties;
import com.tola.rupp.kh.store.SkinCareStore.dto.request.PayWayCallbackRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.request.PayWayPurchaseRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.PayWayCheckPaymentResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.PayWayCheckTransactionResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.PayWayPurchaseResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.PayWayQrPurchaseResponse;
import com.tola.rupp.kh.store.SkinCareStore.exception.ResourceNotFoundException;
import com.tola.rupp.kh.store.SkinCareStore.service.AddToCartService;
import com.tola.rupp.kh.store.SkinCareStore.service.BarCodeService;
import com.tola.rupp.kh.store.SkinCareStore.service.PayWayPaymentService;
import com.tola.rupp.kh.store.SkinCareStore.util.GenerateCodeNumber;
import com.tola.rupp.kh.store.SkinCareStore.util.PayWayHashUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PayWayPaymentServiceImpl implements PayWayPaymentService {

    private final PayWayClient payWayClient;
    private final AbaPaywayProperties properties;
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final PayMentMethodRepository payMentMethodRepository;
    private final ProductRepository productRepository;
    private final GenerateCodeNumber generateCodeNumber;
    private final OrderItemDetailRepository orderItemDetailRepository;
    private final BarCodeService barCodeService;
    private final AddToCartService addToCartService;

    private static final DateTimeFormatter UTC_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss").withZone(ZoneOffset.UTC);

    @Override
    @Transactional
    @Auditable(actions = AuditActions.CREATE, module = "PAYMENT", description = "Initiated PayWay Purchase")
    public PayWayPurchaseResponse createPurchase(PayWayPurchaseRequest request) {

        Order order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + request.orderId()));

        Payment existing = paymentRepository.findByOrder_Id(request.orderId()).orElse(null);
        if (existing != null && existing.getStatus() == PaymentStatus.PAID) {
            throw new IllegalStateException("Order has already been paid: " + order.getId());
        }

        BigDecimal amount = (order.getTotalAmount() != null) ? order.getTotalAmount() : request.amount();
        String amountStr = amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
        String currency = request.currency().toUpperCase();

        String tranId = generateCodeNumber.generateCodeGetWay();
        String reqTime = UTC_FORMATTER.format(Instant.now());

        String returnUrlEncoded = encodeBase64(properties.returnUrl());
        String customFieldsEncoded = encodeBase64("{\"order_id\":\"" + request.orderId() + "\"}");

        String firstname = Objects.toString(request.firstName(), "");
        String lastname = Objects.toString(request.lastName(), "");
        String email = Objects.toString(request.email(), "");
        String phone = Objects.toString(request.phone(), "");
        String cancelUrl = Objects.toString(properties.cancelUrl(), "");
        String continueSuccessUrl = Objects.toString(properties.continueSuccessUrl(), "");
        String type = "purchase";
        String paymentOption = "abapay_khqr";

        String items = "";
        String shipping = "";
        String returnDeeplink = "";
        String returnParams = "";
        String payout = "";
        String lifetime = "30";
        String additionalParams = "";
        String googlePayToken = "";
        String skipSuccessPage = "0";

        String hashData = buildPurchaseHashData(
                reqTime, properties.merchantId(), tranId, amountStr, items, shipping,
                firstname, lastname, email, phone, type, paymentOption,
                returnUrlEncoded, cancelUrl, continueSuccessUrl, returnDeeplink,
                currency, customFieldsEncoded, returnParams, payout, lifetime,
                additionalParams, googlePayToken, skipSuccessPage
        );

        String hash = PayWayHashUtil.hmacSha512(hashData, properties.apiKey());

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

        String checkoutHtml = payWayClient.purchase(form);

        Payment payment = (existing != null) ? existing : new Payment();
        payment.setOrder(order);
        payment.setGatewayTransactionId(tranId);
        payment.setAmount(amount);
        payment.setCurrency(currency);
        payment.setStatus(PaymentStatus.PENDING);
        paymentRepository.save(payment);

        return new PayWayPurchaseResponse(request.orderId(), tranId, checkoutHtml);
    }

    @Override
    @Transactional
    @Auditable(actions = AuditActions.CREATE, module = "PAYMENT", description = "Initiated PayWay QR Purchase")
    public PayWayQrPurchaseResponse createQrPurchase(PayWayPurchaseRequest request) {

        Order order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + request.orderId()));

        Payment existing = paymentRepository.findByOrder_Id(request.orderId()).orElse(null);
        if (existing != null && existing.getStatus() == PaymentStatus.PAID) {
            throw new IllegalStateException("Order has already been paid: " + order.getId());
        }

        PaymentMethod paymentMethod = resolvePaymentMethod(request.paymentMethodId());

        BigDecimal amount = (order.getTotalAmount() != null) ? order.getTotalAmount() : request.amount();
        String amountStr = amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
        String currency = request.currency().toUpperCase();

        String tranId = generateCodeNumber.generateCodeGetWay();
        String reqTime = UTC_FORMATTER.format(Instant.now());
        String paymentOption = "abapay_khqr_deeplink";

        String returnUrlEncoded = encodeBase64(properties.returnUrl());
        String customFieldsEncoded = encodeBase64("{\"order_id\":\"" + request.orderId() + "\"}");

        String firstname = Objects.toString(request.firstName(), "");
        String lastname = Objects.toString(request.lastName(), "");
        String email = Objects.toString(request.email(), "");
        String phone = Objects.toString(request.phone(), "");
        String cancelUrl = Objects.toString(properties.cancelUrl(), "");
        String continueSuccessUrl = Objects.toString(properties.continueSuccessUrl(), "");
        String type = "purchase";

        String items = "";
        String shipping = "";
        String returnDeeplink = "";
        String returnParams = "";
        String payout = "";
        String lifetime = "15";
        String additionalParams = "";
        String googlePayToken = "";
        String skipSuccessPage = "0";

        String hashData = buildPurchaseHashData(
                reqTime, properties.merchantId(), tranId, amountStr, items, shipping,
                firstname, lastname, email, phone, type, paymentOption,
                returnUrlEncoded, cancelUrl, continueSuccessUrl, returnDeeplink,
                currency, customFieldsEncoded, returnParams, payout, lifetime,
                additionalParams, googlePayToken, skipSuccessPage
        );

        String hash = PayWayHashUtil.hmacSha512(hashData, properties.apiKey());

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

        PayWayQrPurchaseResponse rawResponse;
        try {
            rawResponse = payWayClient.purchaseQr(form);
        } catch (Exception e) {
            log.error("PayWay purchaseQr call failed for orderId: {}, tranId: {}", request.orderId(), tranId, e);
            throw new RuntimeException("PayWay purchaseQr call failed: " + e.getMessage(), e);
        }

        String qrString = rawResponse.qrString() != null
                ? rawResponse.qrString()
                : PayWayHashUtil.extractQrPayloadFromDeeplink(rawResponse.abapayDeeplink());

        Payment payment = (existing != null) ? existing : new Payment();
        payment.setOrder(order);
        payment.setGatewayTransactionId(tranId);
        payment.setAmount(amount);
        if (paymentMethod != null) {
            payment.setPaymentMethod(paymentMethod);
        }
        payment.setCurrency(currency);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setBakongMd5(qrString);
        payment.setIsActive(true);

        paymentRepository.saveAndFlush(payment);

        return new PayWayQrPurchaseResponse(
                request.orderId(),
                tranId,
                qrString,
                rawResponse.abapayDeeplink(),
                rawResponse.checkoutQrUrl(),
                rawResponse.status()
        );
    }

    private PaymentMethod resolvePaymentMethod(String paymentMethodIdStr) {
        if (paymentMethodIdStr != null && !paymentMethodIdStr.isBlank()) {
            try {
                UUID paymentMethodId = UUID.fromString(paymentMethodIdStr);
                return payMentMethodRepository.findById(paymentMethodId).orElse(null);
            } catch (IllegalArgumentException ignored) {
                log.debug("Payment method ID is not a valid UUID: {}", paymentMethodIdStr);
            }
        }
        return payMentMethodRepository.findByPaymentMethod("ABA PayWay")
                .or(() -> payMentMethodRepository.findByPaymentMethod("ABA"))
                .or(() -> payMentMethodRepository.findByPaymentMethod("KHQR"))
                .orElse(null);
    }

    @Override
    @Transactional
    public void handleCallback(PayWayCallbackRequest request, Map<String, Object> rawBody, String signature) {
        if (request == null || request.tranId() == null || request.tranId().isBlank()) {
            throw new IllegalArgumentException("Invalid PayWay callback payload: missing tran_id");
        }

        log.info("Processing PayWay callback for tran_id: {}, status: {}, apv: {}",
                request.tranId(), request.status(), request.apv());

        Payment payment = paymentRepository
                .findByGatewayTransactionId(request.tranId())
                .orElseThrow(() -> new IllegalArgumentException("Payment not found for tran_id: " + request.tranId()));

        if (payment.getStatus() == PaymentStatus.PAID) {
            log.info("Payment for tran_id: {} is already PAID. Skipping duplicate callback.", request.tranId());
            return;
        }

        if (!"0".equals(request.status())) {
            log.warn("PayWay callback reported non-zero status: {} for tran_id: {}", request.status(), request.tranId());
            payment.setStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);
            return;
        }

        // Optional currency verification if present in the callback payload
        if (request.paymentCurrency() != null && !request.paymentCurrency().isBlank()) {
            if (!payment.getCurrency().equalsIgnoreCase(request.paymentCurrency())) {
                log.warn("Payment currency mismatch in callback. Expected: {}, Got: {}",
                        payment.getCurrency(), request.paymentCurrency());
                payment.setStatus(PaymentStatus.FAILED);
                paymentRepository.save(payment);
                return;
            }
        }

        // Authoritative verification directly via PayWay check-transaction-2 API
        PayWayCheckTransactionResponse checkResponse = checkTransaction(request.tranId());
        if (checkResponse == null || checkResponse.data() == null) {
            throw new IllegalStateException("PayWay checkTransaction returned empty data for tran_id: " + request.tranId());
        }

        PayWayCheckTransactionResponse.Data data = checkResponse.data();
        boolean isApproved = "APPROVED".equalsIgnoreCase(data.paymentStatus())
                || Integer.valueOf(0).equals(data.paymentStatusCode());

        if (!isApproved) {
            log.warn("PayWay checkTransaction returned unapproved state: status={}, code={} for tran_id: {}",
                    data.paymentStatus(), data.paymentStatusCode(), request.tranId());
            payment.setStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);
            return;
        }

        String reference = request.bankRef() != null && !request.bankRef().isBlank()
                ? request.bankRef()
                : (request.apv() != null && !request.apv().isBlank() ? request.apv() : data.apv());

        completeSuccessfulPayment(payment, reference != null ? reference : request.tranId());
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
    public PayWayCheckPaymentResponse checkPayment(String tranId) {
        if (tranId == null || tranId.isBlank()) {
            throw new IllegalArgumentException("Transaction ID (tran_id) is required");
        }

        Payment payment = paymentRepository.findByGatewayTransactionId(tranId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for tran_id: " + tranId));

        Order order = payment.getOrder();

        // 1. If already completed, return status immediately
        if (payment.getStatus() == PaymentStatus.PAID) {
            return new PayWayCheckPaymentResponse(
                    order.getId(),
                    order.getOrderNumber(),
                    tranId,
                    payment.getStatus(),
                    order.getOrderStatus(),
                    payment.getAmount(),
                    payment.getCurrency(),
                    payment.getTransactionReference(),
                    payment.getPaidAt(),
                    "Payment has already been completed successfully"
            );
        }

        // 2. Query PayWay check-transaction-2 API
        PayWayCheckTransactionResponse checkResponse;
        try {
            checkResponse = checkTransaction(tranId);
        } catch (Exception e) {
            log.error("PayWay checkTransaction query failed for tran_id: {}", tranId, e);
            return new PayWayCheckPaymentResponse(
                    order.getId(),
                    order.getOrderNumber(),
                    tranId,
                    payment.getStatus(),
                    order.getOrderStatus(),
                    payment.getAmount(),
                    payment.getCurrency(),
                    payment.getTransactionReference(),
                    payment.getPaidAt(),
                    "Unable to verify transaction with PayWay: " + e.getMessage()
            );
        }

        if (checkResponse == null || checkResponse.data() == null) {
            return new PayWayCheckPaymentResponse(
                    order.getId(),
                    order.getOrderNumber(),
                    tranId,
                    payment.getStatus(),
                    order.getOrderStatus(),
                    payment.getAmount(),
                    payment.getCurrency(),
                    payment.getTransactionReference(),
                    payment.getPaidAt(),
                    "No transaction details returned by PayWay"
            );
        }

        PayWayCheckTransactionResponse.Data data = checkResponse.data();
        boolean isApproved = "APPROVED".equalsIgnoreCase(data.paymentStatus())
                || Integer.valueOf(0).equals(data.paymentStatusCode());

        if (isApproved) {
            String reference = data.apv() != null && !data.apv().isBlank() ? data.apv() : tranId;
            completeSuccessfulPayment(payment, reference);

            return new PayWayCheckPaymentResponse(
                    order.getId(),
                    order.getOrderNumber(),
                    tranId,
                    PaymentStatus.PAID,
                    OrderStatus.PAID,
                    payment.getAmount(),
                    payment.getCurrency(),
                    payment.getTransactionReference(),
                    payment.getPaidAt(),
                    "Payment completed successfully"
            );
        } else if ("DECLINED".equalsIgnoreCase(data.paymentStatus()) || "FAILED".equalsIgnoreCase(data.paymentStatus())) {
            payment.setStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);

            return new PayWayCheckPaymentResponse(
                    order.getId(),
                    order.getOrderNumber(),
                    tranId,
                    PaymentStatus.FAILED,
                    order.getOrderStatus(),
                    payment.getAmount(),
                    payment.getCurrency(),
                    payment.getTransactionReference(),
                    payment.getPaidAt(),
                    "Payment was declined by PayWay"
            );
        } else {
            return new PayWayCheckPaymentResponse(
                    order.getId(),
                    order.getOrderNumber(),
                    tranId,
                    PaymentStatus.PENDING,
                    order.getOrderStatus(),
                    payment.getAmount(),
                    payment.getCurrency(),
                    payment.getTransactionReference(),
                    payment.getPaidAt(),
                    "Payment is pending customer authorization"
            );
        }
    }

    @Override
    @Transactional
    public PayWayCheckPaymentResponse checkPaymentByOrderId(UUID orderId) {
        Payment payment = paymentRepository.findByOrder_Id(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for orderId: " + orderId));

        if (payment.getGatewayTransactionId() == null || payment.getGatewayTransactionId().isBlank()) {
            throw new IllegalStateException("Payment for order " + orderId + " does not have a PayWay transaction ID");
        }

        return checkPayment(payment.getGatewayTransactionId());
    }

    private void completeSuccessfulPayment(Payment payment, String reference) {
        if (payment.getStatus() == PaymentStatus.PAID) {
            return;
        }

        payment.setStatus(PaymentStatus.PAID);
        if (reference != null && !reference.isBlank()) {
            payment.setTransactionReference(reference);
        }
        payment.setPaidAt(LocalDateTime.now());
        paymentRepository.save(payment);

        Order order = payment.getOrder();
        if (order != null) {
            order.setOrderStatus(OrderStatus.PAID);
            orderRepository.save(order);

            // 1. Clear the buyer's active cart items
            if (order.getUser() != null) {
                addToCartService.clearActiveCartItems(order.getUser());
            }

            // 2. Mark barcodes as sold and decrement product inventory
            orderItemDetailRepository.findByIdOrderId(order.getId())
                    .forEach(item -> {
                        if (item.getProduct() != null) {
                            barCodeService.markBarcodesSold(
                                    item.getProduct().getId(),
                                    item.getQuantity()
                            );
                            Product product = item.getProduct();
                            int currentStock = Optional.ofNullable(product.getAvailableStock()).orElse(0);
                            product.setAvailableStock(Math.max(0, currentStock - item.getQuantity()));
                            productRepository.save(product);
                        }
                    });
        }
        log.info("PayWay payment successfully completed for order: {}, tranId: {}",
                order != null ? order.getId() : null, payment.getGatewayTransactionId());
    }

    @Override
    @Transactional
    @Auditable(actions = AuditActions.UPDATE, module = "PAYMENT", description = "Cancelled PayWay Payment")
    public void cancelPayment(UUID orderId) {
        Payment payment = paymentRepository
                .findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for order: " + orderId));
        payment.setStatus(PaymentStatus.CANCELLED);
        paymentRepository.save(payment);
    }

    private String buildPurchaseHashData(
            String reqTime, String merchantId, String tranId, String amount, String items,
            String shipping, String firstname, String lastname, String email, String phone,
            String type, String paymentOption, String returnUrl, String cancelUrl,
            String continueSuccessUrl, String returnDeeplink, String currency, String customFields,
            String returnParams, String payout, String lifetime, String additionalParams,
            String googlePayToken, String skipSuccessPage
    ) {
        return reqTime + merchantId + tranId + amount + items + shipping + firstname + lastname
                + email + phone + type + paymentOption + returnUrl + cancelUrl + continueSuccessUrl
                + returnDeeplink + currency + customFields + returnParams + payout + lifetime
                + additionalParams + googlePayToken + skipSuccessPage;
    }

    private String encodeBase64(String value) {
        if (value == null || value.isBlank()) return "";
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }
}
