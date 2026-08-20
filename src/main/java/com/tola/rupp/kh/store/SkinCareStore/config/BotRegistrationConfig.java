package com.tola.rupp.kh.store.SkinCareStore.config;

import com.tola.rupp.kh.store.SkinCareStore.telegram.ProductTelegramBot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@Configuration
public class BotRegistrationConfig {

    private static final Logger log = LoggerFactory.getLogger(BotRegistrationConfig.class);

    @Bean
    public CommandLineRunner registerBot(ProductTelegramBot productTelegramBot) {
        return args -> {
            TelegramBotsApi telegramBotsApi = new TelegramBotsApi(DefaultBotSession.class);
            try {
                telegramBotsApi.registerBot(productTelegramBot);
                log.info("Telegram bot registered and polling for updates.");
            } catch (TelegramApiException e) {
                log.error("Failed to register Telegram bot", e);
            }
        };
    }
}
