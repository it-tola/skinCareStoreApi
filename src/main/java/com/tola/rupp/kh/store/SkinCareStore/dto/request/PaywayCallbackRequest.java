package com.tola.rupp.kh.store.SkinCareStore.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

/** JSON that PayWay POSTs to your return_url. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PaywayCallbackRequest(
        @JsonProperty("tran_id") String tranId,
        @JsonProperty("apv") String apv,
        @JsonProperty("status") String status,
        @JsonProperty("return_params") String returnParams,
        @JsonProperty("original_amount") BigDecimal originalAmount,
        @JsonProperty("original_currency") String originalCurrency,
        @JsonProperty("payment_amount") BigDecimal paymentAmount,
        @JsonProperty("payment_currency") String paymentCurrency,
        @JsonProperty("total_amount") BigDecimal totalAmount,
        @JsonProperty("discount_amount") BigDecimal discountAmount,
        @JsonProperty("transaction_date") String transactionDate,
        @JsonProperty("first_name") String firstName,
        @JsonProperty("last_name") String lastName,
        @JsonProperty("email") String email,
        @JsonProperty("phone") String phone,
        @JsonProperty("bank_ref") String bankRef,
        @JsonProperty("payment_type") String paymentType,
        @JsonProperty("payer_account") String payerAccount,
        @JsonProperty("bank_name") String bankName,
        @JsonProperty("card_source") String cardSource) {
}
