package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.dto.request.PayWayCallbackRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.request.PayWayPurchaseRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.PayWayCheckPaymentResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.PayWayCheckTransactionResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.PayWayPurchaseResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.PayWayQrPurchaseResponse;

import java.util.Map;
import java.util.UUID;

public interface PayWayPaymentService {

    PayWayPurchaseResponse createPurchase(PayWayPurchaseRequest request);

    PayWayQrPurchaseResponse createQrPurchase(PayWayPurchaseRequest request);

    void handleCallback(PayWayCallbackRequest request, Map<String, Object> rawBody, String signature);

    PayWayCheckTransactionResponse checkTransaction(String tranId);

    PayWayCheckPaymentResponse checkPayment(String tranId);

    PayWayCheckPaymentResponse checkPaymentByOrderId(UUID orderId);

    void cancelPayment(UUID orderId);
}
