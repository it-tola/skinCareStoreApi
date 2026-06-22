package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Product;
import com.tola.rupp.kh.store.SkinCareStore.dto.ProductDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface ProductService {
    Product create(Product product);

    Optional<ProductDto> getById(UUID id);

    Product update(UUID id, Product product);

    Page<ProductDto> getAll(Pageable pageable);

    List<ProductDto> retrievedProduct();

    List<Product> deleted(UUID id);

    Product setSalePrice(UUID id, Product  salePrice);

    Page<Product> getProduct(Map<String, String> param, Pageable pageable);

}
