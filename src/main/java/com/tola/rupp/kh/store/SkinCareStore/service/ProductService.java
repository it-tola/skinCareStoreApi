package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Product;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.ProductImage;
import com.tola.rupp.kh.store.SkinCareStore.dto.ProductDto;
import com.tola.rupp.kh.store.SkinCareStore.dto.UploadProductImageDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface ProductService {
    Product create(Product product);

    List<UploadProductImageDto> createProductImage(UUID productId, List<MultipartFile> images) throws IllegalAccessException;

    Optional<ProductDto> getById(UUID id);

    Product update(UUID id, Product product);

    Page<ProductDto> getAll(Pageable pageable);

    List<ProductDto> retrievedProduct();

    List<Product> deleted(UUID id);

    Product setSalePrice(UUID id, Product  salePrice);

//    Page<Product> getProduct(Map<String, String> param, Pageable pageable);

    List<ProductDto> getAllProducts();

    ProductDto getProductById(UUID id);

    Page<ProductDto> searchProducts(String search, Pageable pageable);
}
