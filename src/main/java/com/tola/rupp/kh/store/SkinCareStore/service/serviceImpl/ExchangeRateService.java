package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.tola.rupp.kh.store.SkinCareStore.dto.response.ExchangeResponse;
import com.tola.rupp.kh.store.SkinCareStore.infrastructure.ExchangeMoneyInfrastructure;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

@Service
public class ExchangeRateService {

    private final RestClient restClient = RestClient.create();

    public Double getUsdToKhrRate() {
        ExchangeResponse response = restClient
                .get()
                .uri(ExchangeMoneyInfrastructure.MONEY_EXCHANGE_URL)
                .retrieve()
                .body(ExchangeResponse.class);
        assert response != null;
        return response.rates().get("KHR");
    }

    public BigDecimal convertUsdToKhr(BigDecimal amountUsd) {

        Double rate = getUsdToKhrRate();

        return amountUsd.multiply(BigDecimal.valueOf(rate));
    }
}