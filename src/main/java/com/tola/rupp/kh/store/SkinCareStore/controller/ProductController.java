package com.tola.rupp.kh.store.SkinCareStore.controller;

import com.tola.rupp.kh.store.SkinCareStore.Mapper.ProductImportHistoryMapper;
import com.tola.rupp.kh.store.SkinCareStore.Mapper.ProductMapper;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Product;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.ProductImportHistory;
import com.tola.rupp.kh.store.SkinCareStore.data.MultipleResponse;
import com.tola.rupp.kh.store.SkinCareStore.data.SingleResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.ProductDto;
import com.tola.rupp.kh.store.SkinCareStore.dto.ProductImportHistoryDto;
import com.tola.rupp.kh.store.SkinCareStore.service.ProductImportHistoryService;
import com.tola.rupp.kh.store.SkinCareStore.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("product")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;
    private final ProductImportHistoryMapper productImportHistoryMapper;
    private final ProductImportHistoryService productImportHistoryService;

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
    public ResponseEntity<SingleResponse<Optional<ProductDto>>> getById(@PathVariable UUID id){
        Optional<ProductDto> byId = productService.getById(id);
        return ResponseEntity
                .ok(SingleResponse
                        .success("Product is created successfully", byId));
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

    @PatchMapping("{id}")
    public ResponseEntity<SingleResponse<List<ProductDto>>> deleteById(@PathVariable UUID id){
        List<Product> deleted = productService.deleted(id);
        List<ProductDto> list = deleted
                .stream()
                .map(ProductMapper.INSTANCE::toResponse)
                .toList();
        return ResponseEntity.ok(SingleResponse.success("Product is deleted successfully",list));
    }

    @PostMapping("/importProduct")
    public ResponseEntity<SingleResponse<ProductImportHistoryDto>> create(@RequestBody @Validated ProductImportHistoryDto productImportHistoryDto){
        ProductImportHistory entity = productImportHistoryMapper.toEntity(productImportHistoryDto);
        entity = productImportHistoryService.create(entity);
        return ResponseEntity
                .ok(SingleResponse
                .success("Import Product Successfully", productImportHistoryMapper.toResponse(entity)));
    }

    @GetMapping("/search")
    public ResponseEntity<SingleResponse<ProductDto>> getProduct(@RequestParam Map<String, String> params) {
        List<ProductDto> product = productService.getProduct(params)
                .stream()
                .map(ProductMapper.INSTANCE::toResponse)
                .toList().reversed();
        return ResponseEntity.ok(SingleResponse.success("Find Items successfully", (ProductDto) product));
    }

    @GetMapping
    public ResponseEntity<MultipleResponse<ProductDto>> retrieved(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<ProductDto> products = productService.getAll(pageable);

        return ResponseEntity.ok(
                MultipleResponse.success("Retrieved successfully.", products)
        );
    }
}
