package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.dto.EncryptedPayloadDto;

public interface PayloadDecryptionService {
    /**
     * @author Tola
     * Reverses the frontend's hybrid encryption and returns the
     * recovered plaintext JSON string:
     * 1. RSA-OAEP (SHA-256) decrypt payload.key with the server's
     *    private key to recover the raw AES-256 key.
     * 2. AES-256-GCM decrypt payload.data using that key and payload.iv.
     * <p>
     * Previously this was `void` — the decrypted bytes were computed
     * inside the method and then discarded, which is the entire cause
     * of every field coming back null. Callers need the plaintext back
     * to deserialize it into a real DTO.
     */
    String decrypt(EncryptedPayloadDto payload) throws Exception;
}