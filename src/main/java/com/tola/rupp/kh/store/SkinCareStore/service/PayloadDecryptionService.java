package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.dto.EncryptedPayloadDto;
import com.tola.rupp.kh.store.SkinCareStore.dto.EncryptedResponseDto;

public interface PayloadDecryptionService {

    /**
     * Decrypts hybrid RSA + AES-256-GCM encrypted request payload.
     */
    String decrypt(EncryptedPayloadDto payload) throws Exception;

    /**
     * Unwraps and extracts the client's ephemeral AES-256 key from the RSA-OAEP encrypted key.
     */
    byte[] extractAesKey(EncryptedPayloadDto payload) throws Exception;

    /**
     * Decrypts the payload with a pre-extracted AES-256 key.
     */
    String decryptWithKey(EncryptedPayloadDto payload, byte[] rawAesKey) throws Exception;

    /**
     * Encrypts a plaintext JSON response using AES-256-GCM with the client's AES key.
     */
    EncryptedResponseDto encryptWithKey(String plaintextJson, byte[] rawAesKey) throws Exception;

    /**
     * Encrypts a plaintext JSON response using AES-256-GCM with the server's default secret key.
     */
    EncryptedResponseDto encryptWithDefaultKey(String plaintextJson) throws Exception;
}
