package com.tola.rupp.kh.store.SkinCareStore.Repository;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.ProductImportHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductImportHistoryRepository extends JpaRepository<ProductImportHistory, UUID> {

    Optional<ProductImportHistory> findBySupplierIdAndProductName(UUID id, String productName);
}
