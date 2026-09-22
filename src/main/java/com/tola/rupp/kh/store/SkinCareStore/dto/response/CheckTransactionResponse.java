package com.tola.rupp.kh.store.SkinCareStore.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CheckTransactionResponse(Data data) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Data(
            @JsonProperty("payment_status_code") Integer paymentStatusCode,
            @JsonProperty("payment_status") String paymentStatus,
            @JsonProperty("total_amount") BigDecimal totalAmount,
            @JsonProperty("original_amount") BigDecimal originalAmount,
            @JsonProperty("refund_amount") BigDecimal refundAmount,
            @JsonProperty("discount_amount") BigDecimal discountAmount,
            @JsonProperty("payment_amount") BigDecimal paymentAmount,
            @JsonProperty("payment_currency") String paymentCurrency,
            @JsonProperty("apv") String apv,
            @JsonProperty("transaction_date") String transactionDate,
            Status status) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Status(
            String code,
            String message,
            @JsonProperty("tran_id") String tranId) {
    }
}
