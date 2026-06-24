package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.tola.rupp.kh.store.SkinCareStore.config.BaKongConfig;
import com.tola.rupp.kh.store.SkinCareStore.dto.BaKongDto;
import com.tola.rupp.kh.store.SkinCareStore.infrastructure.BaKongInfrastructure;
import com.tola.rupp.kh.store.SkinCareStore.service.BaKongService;
import kh.gov.nbc.bakong_khqr.BakongKHQR;
import kh.gov.nbc.bakong_khqr.model.IndividualInfo;
import kh.gov.nbc.bakong_khqr.model.KHQRCurrency;
import kh.gov.nbc.bakong_khqr.model.KHQRData;
import kh.gov.nbc.bakong_khqr.model.KHQRResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.Serializable;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class BaKongServiceImpl extends BaKongConfig implements BaKongService {

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public Map<String, Serializable> generateQrCode(BaKongDto dto) {

        try {
            IndividualInfo info = builderIndividualInfo(dto);

            KHQRResponse<KHQRData> response = BakongKHQR.generateIndividual(info);
            log.info("KHMER RESPONSE: {}", response);

            if (response.getKHQRStatus() != null && response.getKHQRStatus().getCode() == 0) {
                return Map.of(
                        "qr", response.getData().getQr(),
                        "md5", response.getData().getMd5(),
                        "amount", dto.amount(),
                        "transactionId", dto.transactionId()
                );
            }

            return Map.of(
                    "error",
                    response.getKHQRStatus() != null
                            ? response.getKHQRStatus().getMessage()
                            : "Null response from KHQR"
            );

        } catch (Exception e) {
            log.error("QR GENERATION ERROR: ", e);
            return Map.of("error", e.getMessage());
        }
    }

    @Override
    public Map<String, Object> checkPayment(String md5) {

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + getToken());

            Map<String, Object> body = Map.of("md5", md5);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(
                    BaKongInfrastructure.CHECK_PAYMENT_URL,
                    entity,
                    Map.class
            );
            if (response.getBody() != null && response.getBody().get("responseCode").equals(0)) {
                return Map.of("data", response.getBody());
            }
            return Map.of("error", "Payment not completed");
        } catch (Exception e) {
            log.error("CHECK PAYMENT ERROR: ", e);
            return Map.of("error", e.getMessage());
        }
    }

    @Override
    public IndividualInfo builderIndividualInfo(BaKongDto dto) {

        IndividualInfo info = new IndividualInfo();

        info.setBakongAccountId(getBankAccountId());
        info.setCurrency(
                "USD".equalsIgnoreCase(dto.currency())
                        ? KHQRCurrency.USD
                        : KHQRCurrency.KHR
        );
        info.setMerchantName(getMerchantName());
        info.setMerchantCity(getMerchantCity());
        info.setMobileNumber(getMobileNumber());

        // REMOVE THIS
        // info.setAcquiringBank("BAKING");

        info.setAmount(dto.amount().doubleValue());

        info.setMerchantAlternateLanguagePreference("KM");
        info.setMerchantNameAlternateLanguage(getMerchantName());

        info.setBillNumber(dto.transactionId());
        info.setPurposeOfTransaction("Purchase Product");
        info.setStoreLabel("SkinCare Store");
        info.setTerminalLabel("POS-001");
        info.setExpirationTimestamp(System.currentTimeMillis() + 60 * 1000);

        return info;
    }
}