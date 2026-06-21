package com.tola.rupp.kh.store.SkinCareStore.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@Data
public class BaKongConfig {

    @Value("${bakong.token}")
    private String token;

    @Value("${bakong.bankAccountId}")
    private String bankAccountId;

    @Value("${bakong.merchantName}")
    private String merchantName;

    @Value("${bakong.merchantCity}")
    private String merchantCity;

    @Value("${bakong.mobileNumber}")
    private String mobileNumber;
}