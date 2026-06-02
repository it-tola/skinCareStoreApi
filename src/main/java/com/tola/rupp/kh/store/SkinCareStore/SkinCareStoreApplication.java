package com.tola.rupp.kh.store.SkinCareStore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@EnableCaching
public class SkinCareStoreApplication {

	public static void main(String[] args) {
		SpringApplication.run(SkinCareStoreApplication.class, args);
	}

}
