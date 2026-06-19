package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.tola.rupp.kh.store.SkinCareStore.Mapper.BarCodeMapper;
import com.tola.rupp.kh.store.SkinCareStore.Repository.BarCodeRepository;
import com.tola.rupp.kh.store.SkinCareStore.Repository.ProductRepository;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Product;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.ProductBarcode;
import com.tola.rupp.kh.store.SkinCareStore.common.enums.BarcodeStatus;
import com.tola.rupp.kh.store.SkinCareStore.dto.BarCodeDto;
import com.tola.rupp.kh.store.SkinCareStore.exception.DuplicateResourceException;
import com.tola.rupp.kh.store.SkinCareStore.exception.ResourceNotFoundException;
import com.tola.rupp.kh.store.SkinCareStore.service.BarCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BarCodeServiceImpl implements BarCodeService {
    private final BarCodeRepository barCodeRepository;
    private final ProductRepository productRepository;
    private final BarCodeMapper barCodeMapper;

    @Override
    public List<BarCodeDto> create(UUID productId, List<String> barcodes) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));

        List<String> existing = barCodeRepository.findAllByBarcodeIn(barcodes)
                .stream()
                .map(ProductBarcode::getBarcode)
                .toList();

        List<String> newBarcodes = barcodes.stream()
                .filter(b -> !existing.contains(b))
                .toList();

        if (newBarcodes.isEmpty()) {
            throw new DuplicateResourceException(
                    "All barcodes already exist: " + existing);
        }

        List<ProductBarcode> entities = newBarcodes.stream()
                .map(barcode -> {
                    ProductBarcode entity = new ProductBarcode();
                    entity.setBarcode(barcode);
                    entity.setProduct(product);
                    entity.setStatus(BarcodeStatus.unsold);
                    entity.setIsActive(true);
                    return entity;
                })
                .toList();

        List<ProductBarcode> saved = barCodeRepository.saveAll(entities);
        return barCodeMapper.toDtoList(saved);
    }
}