package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.dto.request.PurchaseRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.CheckTransactionResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.CheckoutResponse;

public interface AbaPaywayService {

    /** Builds the signed form fields for the Purchase API. */
    CheckoutResponse buildCheckout(PurchaseRequest request);

    /** Calls the Check Transaction API (transactions created within the last 7 days). */
    CheckTransactionResponse checkTransaction(String tranId);

    /** Verifies the X-PayWay-HMAC-SHA512 header against the raw callback body. */
    boolean verifyCallbackSignature(String rawBody, String receivedSignature);

}
