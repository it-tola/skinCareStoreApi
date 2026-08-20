package com.tola.rupp.kh.store.SkinCareStore.controller;

import com.tola.rupp.kh.store.SkinCareStore.Mapper.SupplierMapper;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Supplier;
import com.tola.rupp.kh.store.SkinCareStore.data.SingleResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.SupplierDto;
import com.tola.rupp.kh.store.SkinCareStore.service.SupplierService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/supplier")
@RequiredArgsConstructor
public class SupplierController {
    private final SupplierService supplierService;

    @PostMapping
    public ResponseEntity<SingleResponse<SupplierDto>> create(@RequestBody SupplierDto supplierDto) {
        Supplier request = SupplierMapper.INSTANCE.toRequest(supplierDto);
        Supplier supplier = supplierService.create(request);
        return ResponseEntity
                .ok(SingleResponse
                        .success("supplier create successfully", SupplierMapper.INSTANCE.toResponse(supplier)));
    }

    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<SingleResponse<List<SupplierDto>>> retrieved() {
        List<SupplierDto> response = supplierService.getAll();
        return ResponseEntity
                .ok(SingleResponse
                        .success("Supplier retrieved successfully", response)
        );
    }
}
