package com.tola.rupp.kh.store.SkinCareStore.telegram;

import com.tola.rupp.kh.store.SkinCareStore.config.TelegramBotProperties;
import com.tola.rupp.kh.store.SkinCareStore.dto.ProductDto;
import com.tola.rupp.kh.store.SkinCareStore.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.List;
import java.util.UUID;

/**
 * Telegram bot with:
 *  - /start command — shows the product list immediately
 *  - /list command — re-shows the product list
 *  - tap-to-view product detail, including thumbnail image where available,
 *    with a "Back to list" button
 *
 * NOTE: SendPhoto is only attempted when the thumbnail looks like an absolute
 * http(s) URL. If Telegram still can't fetch/parse it as an image, we catch
 * the TelegramApiException locally and fall back to a text-only detail view
 * instead of letting the exception bubble up and kill the whole update.
 */
@Component
public class ProductTelegramBot extends TelegramLongPollingBot {

    private static final Logger log = LoggerFactory.getLogger(ProductTelegramBot.class);

    private final String botUsername;
    private final ProductService productService;

    public ProductTelegramBot(TelegramBotProperties botProperties, ProductService productService) {
        super(botProperties.getToken());
        this.botUsername = botProperties.getUsername();
        this.productService = productService;
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public void onUpdateReceived(Update update) {
        try {
            if (update.hasMessage() && update.getMessage().hasText()) {
                handleTextMessage(update);
            } else if (update.hasCallbackQuery()) {
                handleCallbackQuery(update.getCallbackQuery());
            }
        } catch (TelegramApiException e) {
            log.error("Failed to handle update", e);
        }
    }

    private void handleTextMessage(Update update) throws TelegramApiException {
        String text = update.getMessage().getText().trim();
        long chatId = update.getMessage().getChatId();

        switch (text) {
            case "/start" -> execute(SendMessage.builder()
                    .chatId(chatId)
                    .text(" Welcome to SkinCare Store! Here are our products:")
                    .replyMarkup(listKeyboard())
                    .build());
            case "/list" -> execute(SendMessage.builder()
                    .chatId(chatId)
                    .text("Here are our products:")
                    .replyMarkup(listKeyboard())
                    .build());
            default -> execute(SendMessage.builder()
                    .chatId(chatId)
                    .text("Unknown command. Try /start or /list.")
                    .build());
        }
    }

    private void handleCallbackQuery(CallbackQuery callbackQuery) throws TelegramApiException {
        String data = callbackQuery.getData();
        long chatId = callbackQuery.getMessage().getChatId();
        int messageId = callbackQuery.getMessage().getMessageId();

        execute(new AnswerCallbackQuery(callbackQuery.getId())); // stop loading spinner

        if ("list".equals(data)) {
            showList(chatId, messageId);
            return;
        }

        if (data.startsWith("view:")) {
            UUID productId = UUID.fromString(data.substring("view:".length()));
            showProductDetail(chatId, messageId, productId);
        }
    }

    /**
     * Re-shows the list. A previous item view may have been a photo message,
     * which can't be edited back into plain text, so we delete it and send fresh.
     */
    private void showList(long chatId, int messageId) throws TelegramApiException {
        try {
            execute(EditMessageText.builder()
                    .chatId(chatId)
                    .messageId(messageId)
                    .text("Here are our products:")
                    .replyMarkup(listKeyboard())
                    .build());
        } catch (TelegramApiException e) {
            deleteQuietly(chatId, messageId);
            execute(SendMessage.builder()
                    .chatId(chatId)
                    .text("Here are our products:")
                    .replyMarkup(listKeyboard())
                    .build());
        }
    }

    private void showProductDetail(long chatId, int messageId, UUID productId) throws TelegramApiException {
        ProductDto product;
        try {
            product = productService.getProductById(productId);
        } catch (RuntimeException e) {
            execute(EditMessageText.builder()
                    .chatId(chatId)
                    .messageId(messageId)
                    .text("Product not found.")
                    .replyMarkup(singleButtonKeyboard())
                    .build());
            return;
        }

        String caption = formatProductDetail(product);
        InlineKeyboardMarkup backButton = singleButtonKeyboard();
        String thumbnail = product.getThumbnail();

        if (isValidImageUrl(thumbnail)) {
            deleteQuietly(chatId, messageId);
            try {
                execute(SendPhoto.builder()
                        .chatId(chatId)
                        .photo(new InputFile(thumbnail))
                        .caption(caption)
                        .parseMode("Markdown")
                        .replyMarkup(backButton)
                        .build());
                return;
            } catch (TelegramApiException e) {
                log.warn("Failed to send photo for product {} (thumbnail='{}'), falling back to text",
                        productId, thumbnail, e);
                execute(SendMessage.builder()
                        .chatId(chatId)
                        .text(caption)
                        .parseMode("Markdown")
                        .replyMarkup(backButton)
                        .build());
                return;
            }
        }

        // No usable thumbnail — original message is still text, so edit it in place.
        execute(EditMessageText.builder()
                .chatId(chatId)
                .messageId(messageId)
                .text(caption)
                .parseMode("Markdown")
                .replyMarkup(backButton)
                .build());
    }

    /**
     * Telegram's SendPhoto-by-URL only works reliably with an absolute,
     * publicly reachable http(s) URL that resolves directly to image bytes.
     * Relative paths, blank values, or non-http(s) schemes are rejected here
     * up front so we never even attempt the call with bad data.
     */
    private boolean isValidImageUrl(String url) {
        return url != null
                && !url.isBlank()
                && (url.startsWith("http://") || url.startsWith("https://"));
    }

    private void deleteQuietly(long chatId, int messageId) {
        try {
            execute(DeleteMessage.builder()
                    .chatId(chatId)
                    .messageId(messageId)
                    .build());
        } catch (TelegramApiException e) {
            log.warn("Could not delete message {} in chat {}: {}", messageId, chatId, e.getMessage());
        }
    }

    private String formatProductDetail(ProductDto product) {
        return String.format(
                "*%s*%n" +
                        "Brand: %s%n" +
                        "Category: %s%n" +
                        "Price: $%s%n" +
                        "Stock: %s%n%n" +
                        "%s",
                product.getName(),
                product.getBrandName() != null ? product.getBrandName() : "N/A",
                product.getCategoryName() != null ? product.getCategoryName() : "N/A",
                product.getSalePrice(),
                product.getAvailableStock(),
                product.getDescription()
        );
    }

    private InlineKeyboardMarkup listKeyboard() {
        List<ProductDto> products = productService.getAllProducts();

        List<List<InlineKeyboardButton>> rows = products.stream()
                .map(product -> List.of(InlineKeyboardButton.builder()
                        .text(product.getName())
                        .callbackData("view:" + product.getId())
                        .build()))
                .toList();

        return InlineKeyboardMarkup.builder().keyboard(rows).build();
    }

    private InlineKeyboardMarkup singleButtonKeyboard() {
        InlineKeyboardButton button = InlineKeyboardButton.builder()
                .text("« Back to list")
                .callbackData("list")
                .build();
        return InlineKeyboardMarkup.builder().keyboardRow(List.of(button)).build();
    }
}