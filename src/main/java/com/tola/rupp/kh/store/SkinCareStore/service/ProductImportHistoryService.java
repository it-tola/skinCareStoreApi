package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Product;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.ProductImportHistory;

import java.util.UUID;

public interface ProductImportHistoryService {
    ProductImportHistory create(ProductImportHistory productImportHistory);

    Product findById(UUID id);
}
