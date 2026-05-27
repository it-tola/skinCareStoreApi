package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Product;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductService {
    Product create(Product product);

    Optional<Product> getById(UUID id);

    Product update(UUID id, Product product);

    List<Product> findByIsDeletedTrue(Boolean isDeleted);

}
