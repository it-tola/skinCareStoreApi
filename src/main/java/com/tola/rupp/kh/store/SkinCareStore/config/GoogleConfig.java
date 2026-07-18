package com.tola.rupp.kh.store.SkinCareStore.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Data
@Component
@ConfigurationProperties(prefix = "google.oauth")
public class GoogleConfig {

    private List<String> clientIds;

}