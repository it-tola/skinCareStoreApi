package com.tola.rupp.kh.store.SkinCareStore.controller;

import com.tola.rupp.kh.store.SkinCareStore.Mapper.ProductMapper;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Product;
import com.tola.rupp.kh.store.SkinCareStore.data.SingleResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.ProductDto;
import com.tola.rupp.kh.store.SkinCareStore.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("product")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @PostMapping
    public ResponseEntity<SingleResponse<ProductDto>> create(@RequestBody @Validated ProductDto productDto){

        Product request = ProductMapper.INSTANCE.toRequest(productDto);
        request =  productService.create(request);
        ProductDto response = ProductMapper.INSTANCE.toResponse(request);

        return ResponseEntity
                .ok(SingleResponse
                        .success("Product is created successfully", response));
    }

    @GetMapping("{id}")
    public ResponseEntity<SingleResponse<ProductDto>> getById(@PathVariable UUID id){
        Optional<Product> service = productService.getById(id);
        ProductDto response = ProductMapper.INSTANCE.toResponse(service.get());
        return ResponseEntity
                .ok(SingleResponse
                        .success("Product is created successfully", response));
    }

    @PutMapping("{id}")
    public ResponseEntity<SingleResponse<ProductDto>> update(@PathVariable UUID id, @RequestBody ProductDto productDto){
        Product request = ProductMapper.INSTANCE.toRequest(productDto);
        Product update = productService.update(id, request);
        ProductDto response = ProductMapper.INSTANCE.toResponse(update);

        return ResponseEntity
                .ok(SingleResponse
                        .success("Product is created successfully", response));
    }
}
