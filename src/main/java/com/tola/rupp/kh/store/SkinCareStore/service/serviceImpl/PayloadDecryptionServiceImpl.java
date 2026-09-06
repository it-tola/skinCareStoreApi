package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.tola.rupp.kh.store.SkinCareStore.dto.EncryptedPayloadDto;
import com.tola.rupp.kh.store.SkinCareStore.service.PayloadDecryptionService;
import com.tola.rupp.kh.store.SkinCareStore.service.SecurityKeyService;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Two details that MUST match the frontend's crypto.ts exactly or
 * decryption throws:
 *   - OAEP hash: SHA-256 on both sides (Java defaults to SHA-1 with plain
 *     "RSA/ECB/OAEPPadding" unless OAEPParameterSpec forces SHA-256, to
 *     match Web Crypto's { name: "RSA-OAEP", hash: "SHA-256" }).
 *   - GCM tag: Web Crypto's AES-GCM output has the 16-byte auth tag
 *     appended to the ciphertext. Java's AES/GCM/NoPadding with a
 *     128-bit GCMParameterSpec expects that same layout — don't split
 *     the tag off separately.
 */
@Service
public class PayloadDecryptionServiceImpl implements PayloadDecryptionService {

    private final SecurityKeyService keyService;

    public PayloadDecryptionServiceImpl(SecurityKeyService keyService) {
        this.keyService = keyService;
    }

    @Override
    public String decrypt(EncryptedPayloadDto payload) throws Exception {
        // 1. Unwrap the AES key
        Cipher rsaCipher = Cipher.getInstance("RSA/ECB/OAEPPadding");
        OAEPParameterSpec oaepParams = new OAEPParameterSpec(
                "SHA-256",
                "MGF1",
                new java.security.spec.MGF1ParameterSpec("SHA-256"),
                PSource.PSpecified.DEFAULT
        );
        rsaCipher.init(Cipher.DECRYPT_MODE, keyService.getPrivateKey(), oaepParams);
        byte[] rawAesKey = rsaCipher.doFinal(Base64.getDecoder().decode(payload.getKey()));
        SecretKeySpec aesKey = new SecretKeySpec(rawAesKey, "AES");

        // 2. Decrypt the payload
        byte[] iv = Base64.getDecoder().decode(payload.getIv());
        byte[] ciphertext = Base64.getDecoder().decode(payload.getData());
        Cipher aesCipher = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec gcmSpec = new GCMParameterSpec(128, iv); // 128-bit tag
        aesCipher.init(Cipher.DECRYPT_MODE, aesKey, gcmSpec);
        byte[] plaintext = aesCipher.doFinal(ciphertext);

        // FIX: return the recovered plaintext instead of discarding it.
        return new String(plaintext, StandardCharsets.UTF_8);
    }
}