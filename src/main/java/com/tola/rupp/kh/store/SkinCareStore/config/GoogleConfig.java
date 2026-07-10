package com.tola.rupp.kh.store.SkinCareStore.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


@Data
@Component
@ConfigurationProperties(prefix = "google.oauth")
public class GoogleConfig {

    private String clientId;

}