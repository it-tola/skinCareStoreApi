package com.tola.rupp.kh.store.SkinCareStore.dto;

import java.util.Map;

public record ExchangeResponse(
        Map<String, Double> rates
) {}