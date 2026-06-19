package com.tola.rupp.kh.store.SkinCareStore.Repository;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.ProductImportHistory;
import com.tola.rupp.kh.store.SkinCareStore.dto.ProductImportHistoryDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductImportHistoryRepository extends JpaRepository<ProductImportHistory, UUID> {

    @EntityGraph(value = "ProductImportHistorry.withRelations",attributePaths = {"product", "supplier"})
    Page<ProductImportHistory> findByIsActiveTrue(Pageable pageable);
    long countByIsActiveTrue();

    Optional<ProductImportHistory> findBySupplierIdAndProductName(UUID id, String productName);
}
