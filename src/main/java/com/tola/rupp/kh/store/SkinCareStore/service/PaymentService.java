package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.dto.request.CheckoutRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.CheckoutResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.PaymentStatusResponse;

public interface PaymentService {
    CheckoutResponse createCheckout(CheckoutRequest request);

    /** @return false if the signature is invalid (controller should answer 401) */
    boolean handleCallback(String rawBody, String signature);

    PaymentStatusResponse getStatus(String tranId);
}
