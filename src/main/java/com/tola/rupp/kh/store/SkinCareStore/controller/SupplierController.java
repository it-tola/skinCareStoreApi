package com.tola.rupp.kh.store.SkinCareStore.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tola.rupp.kh.store.SkinCareStore.Mapper.SupplierMapper;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Supplier;
import com.tola.rupp.kh.store.SkinCareStore.data.SingleResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.SupplierDto;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.EncryptedRequestDto;
import com.tola.rupp.kh.store.SkinCareStore.service.PayloadDecryptionService;
import com.tola.rupp.kh.store.SkinCareStore.service.SupplierService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/supplier")
@RequiredArgsConstructor
public class SupplierController {
    private final SupplierService supplierService;
    private final PayloadDecryptionService payloadDecryptionService;
    private final ObjectMapper objectMapper;

    @PostMapping
    public ResponseEntity<SingleResponse<SupplierDto>> create(@RequestBody EncryptedRequestDto body) throws Exception {

        // 1. Decrypt and CAPTURE the plaintext (decrypt() now returns
        //    String instead of void -- that was the whole bug).
        String plaintextJson = payloadDecryptionService.decrypt(body.getPayload());

        // 2. Deserialize the real, decrypted JSON into SupplierDto.
        SupplierDto supplierDto = objectMapper.readValue(plaintextJson, SupplierDto.class);

        Supplier request = SupplierMapper.INSTANCE.toRequest(supplierDto);
        Supplier supplier = supplierService.create(request);

        return ResponseEntity
                .ok(SingleResponse
                        .success("supplier create successfully", SupplierMapper.INSTANCE.toResponse(supplier)));
    }

    @GetMapping
    public ResponseEntity<SingleResponse<List<SupplierDto>>> retrieved() {
        List<SupplierDto> response = supplierService.getAll();
        return ResponseEntity
                .ok(SingleResponse
                        .success("Supplier retrieved successfully", response)
        );
    }
}
