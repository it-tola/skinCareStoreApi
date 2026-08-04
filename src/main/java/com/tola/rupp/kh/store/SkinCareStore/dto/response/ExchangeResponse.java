package com.tola.rupp.kh.store.SkinCareStore.dto.response;

import java.util.Map;

public record ExchangeResponse(
        Map<String, Double> rates
) {}