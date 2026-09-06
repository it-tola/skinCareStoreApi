package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Product;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.ProductImportHistory;
import com.tola.rupp.kh.store.SkinCareStore.dto.ProductImportHistoryDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;
import java.util.UUID;

public interface ProductImportHistoryService {

    ProductImportHistory create(ProductImportHistory productImportHistory);

    Product findById(UUID id);

    Page<ProductImportHistoryDto> getImportHistory(Pageable pageable);

    List<ProductImportHistoryDto> getCachedContent(Pageable pageable);

    ProductImportHistoryDto deleted(UUID id);
}
