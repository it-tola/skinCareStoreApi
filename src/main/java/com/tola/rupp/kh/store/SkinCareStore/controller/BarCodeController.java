package com.tola.rupp.kh.store.SkinCareStore.controller;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.ProductBarcode;
import com.tola.rupp.kh.store.SkinCareStore.data.SingleResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.BarCodeDto;
import com.tola.rupp.kh.store.SkinCareStore.service.BarCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/barCodeScan")
@RequiredArgsConstructor
public class BarCodeController {
    private final BarCodeService barCodeService;

    @PostMapping
    public ResponseEntity<SingleResponse<List<BarCodeDto>>> create(
            @RequestBody BarCodeDto request) {

        List<BarCodeDto> saved = barCodeService.create(
                request.getProductId(),
                request.getBarcode()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(SingleResponse.success("Barcodes created successfully", saved));
    }
}