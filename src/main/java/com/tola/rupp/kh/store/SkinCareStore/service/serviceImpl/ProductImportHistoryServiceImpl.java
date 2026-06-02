package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.tola.rupp.kh.store.SkinCareStore.Repository.ProductImportHistoryRepository;
import com.tola.rupp.kh.store.SkinCareStore.Repository.ProductRepository;
import com.tola.rupp.kh.store.SkinCareStore.Repository.SupplierRepository;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Product;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.ProductImportHistory;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Supplier;
import com.tola.rupp.kh.store.SkinCareStore.exception.ResourceNotFoundException;
import com.tola.rupp.kh.store.SkinCareStore.service.ProductImportHistoryService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class ProductImportHistoryServiceImpl implements ProductImportHistoryService {
    private final ProductImportHistoryRepository productImportHistoryRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;

    @Override
    public Product findById(UUID id){
        return productRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product not found"));
    }

    @Override
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public ProductImportHistory create(ProductImportHistory productImportHistory) {

        UUID productId = Optional.ofNullable(productImportHistory.getProduct())
                .map(Product::getId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        Integer currentStock = Optional.ofNullable(product.getAvailableStock())
                .orElse(0);

        Integer importStock = Optional.ofNullable(productImportHistory.getStockQuantity())
                .orElse(0);

        product.setAvailableStock(currentStock + importStock);
        productRepository.saveAndFlush(product);

        UUID supplierId = Optional.ofNullable(productImportHistory.getSupplier())
                .map(Supplier::getId)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));

        Supplier supplier = supplierRepository.findById(supplierId)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));

        productImportHistory.setProduct(product);
        productImportHistory.setSupplier(supplier);
        productImportHistory.setIsActive(true);

        return productImportHistoryRepository.save(productImportHistory);
    }

}
