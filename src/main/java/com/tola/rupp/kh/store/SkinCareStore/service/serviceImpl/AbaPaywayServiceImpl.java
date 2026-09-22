package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tola.rupp.kh.store.SkinCareStore.config.property.AbaPaywayProperties;
import com.tola.rupp.kh.store.SkinCareStore.dto.request.CheckTransactionRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.request.PurchaseRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.CheckTransactionResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.CheckoutResponse;
import com.tola.rupp.kh.store.SkinCareStore.service.AbaPaywayService;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class AbaPaywayServiceImpl implements AbaPaywayService {

    private static final DateTimeFormatter REQ_TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final String PURCHASE_PATH = "/api/payment-gateway/v1/payments/purchase";
    private static final String CHECK_PATH = "/api/payment-gateway/v1/payments/check-transaction-2";

    private final AbaPaywayProperties props;
    private final ObjectMapper mapper;
    private final RestTemplate rest = new RestTemplate();

    @Override
    public CheckoutResponse buildCheckout(PurchaseRequest r) {
        // IMPORTANT: insertion order IS the hash order defined by PayWay.
        // Every field must exist here (empty string if unused) or the hash will not match.
        Map<String, String> f = new LinkedHashMap<>();
        f.put("req_time", nowUtc());
        f.put("merchant_id", props.merchantId());
        f.put("tran_id", r.tranId());                                    // max 20 chars, unique
        f.put("amount", formatAmount(r.amount(), r.currency()));
        f.put("items", r.items() == null || r.items().isEmpty() ? "" : b64(toJson(r.items())));
        f.put("shipping", "");
        f.put("firstname", nz(r.firstName()));
        f.put("lastname", nz(r.lastName()));
        f.put("email", nz(r.email()));
        f.put("phone", nz(r.phone()));
        f.put("type", "purchase");
        f.put("payment_option", nz(r.paymentOption()));                  // "" = customer chooses
        f.put("return_url", b64(props.returnUrl()));                     // must be Base64
        f.put("cancel_url", nz(props.cancelUrl()));
        f.put("continue_success_url", nz(props.callbackUrl()));
        f.put("return_deeplink", "");                                    // required for mobile app integration
        f.put("currency", r.currency());
        f.put("custom_fields", "");
        f.put("return_params", nz(r.returnParams()));
        f.put("payout", "");
        f.put("lifetime", "");
        f.put("additional_params", "");
        f.put("google_pay_token", "");
        f.put("skip_success_page", "");

        f.put("hash", hmacSha512Base64(String.join("", f.values()), props.apiKey()));

        // Only send non-empty fields (empty ones were hashed as "", so it's still consistent).
        f.values().removeIf(String::isEmpty);

        return new CheckoutResponse(props.baseUrl() + PURCHASE_PATH, f);
    }

    @Override
    public CheckTransactionResponse checkTransaction(String tranId) {
        String reqTime = nowUtc();
        String hash = hmacSha512Base64(reqTime + props.merchantId() + tranId, props.apiKey());

        CheckTransactionRequest body = new CheckTransactionRequest(reqTime, props.merchantId(), tranId, hash);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        return rest.postForObject(
                props.baseUrl() + CHECK_PATH,
                new HttpEntity<>(body, headers),
                CheckTransactionResponse.class);
    }

    /** Port of PayWay's PHP example: ksort -> concat values -> HMAC-SHA512 -> Base64 -> compare. */
    @Override
    public boolean verifyCallbackSignature(String rawBody, String receivedSignature) {
        if (receivedSignature == null || receivedSignature.isBlank()) return false;
        try {
            JsonNode root = mapper.readTree(rawBody);
            TreeMap<String, JsonNode> sorted = new TreeMap<>();
            root.properties().forEach(entry -> sorted.put(entry.getKey(), entry.getValue()));
//            root.fields().forEachRemaining(e -> sorted.put(e.getKey(), e.getValue()));

            StringBuilder b4hash = new StringBuilder();
            sorted.values().forEach(v -> b4hash.append(phpStyleString(v)));

            String expected = hmacSha512Base64(b4hash.toString(), props.apiKey());
            return MessageDigest.isEqual(
                    expected.getBytes(StandardCharsets.UTF_8),
                    receivedSignature.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            return false;
        }
    }

    // ------------------------------------------------------------------ helpers

    /** Mimics how PHP turns decoded JSON values into strings when concatenating. */
    private String phpStyleString(JsonNode v) {
        if (v.isNull()) return "";
        if (v.isBoolean()) return v.asBoolean() ? "1" : "";
        if (v.isNumber()) return v.decimalValue().stripTrailingZeros().toPlainString(); // 100.0 -> "100"
        if (v.isContainerNode()) return v.toString();
        return v.asText();
    }

    private String formatAmount(BigDecimal amount, String currency) {
        int scale = "KHR".equalsIgnoreCase(currency) ? 0 : 2;   // KHR: no decimals (PayWay error 46)
        return amount.setScale(scale, RoundingMode.HALF_UP).toPlainString();
    }

    private String nowUtc() {
        return ZonedDateTime.now(ZoneOffset.UTC).format(REQ_TIME);
    }

    private String toJson(Object o) {
        try {
            return mapper.writeValueAsString(o);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static String b64(String s) {
        return Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8));
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }

    private static String hmacSha512Base64(String data, String key) {
        try {
            Mac mac = Mac.getInstance("HmacSHA512");
            mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
            return Base64.getEncoder().encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("HMAC failure", e);
        }
    }
}
