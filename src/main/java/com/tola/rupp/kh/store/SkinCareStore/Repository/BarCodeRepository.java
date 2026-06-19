package com.tola.rupp.kh.store.SkinCareStore.Repository;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.ProductBarcode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BarCodeRepository extends JpaRepository<ProductBarcode, UUID> {
    List<ProductBarcode> findAllByBarcodeIn(List<String> barcodes);
}
