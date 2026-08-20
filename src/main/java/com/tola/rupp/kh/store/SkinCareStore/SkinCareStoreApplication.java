package com.tola.rupp.kh.store.SkinCareStore;

import com.tola.rupp.kh.store.SkinCareStore.config.LlamaProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@EnableCaching
@EnableConfigurationProperties(LlamaProperties.class)
public class SkinCareStoreApplication {

	public static void main(String[] args) {
		SpringApplication.run(SkinCareStoreApplication.class, args);
	}

}
