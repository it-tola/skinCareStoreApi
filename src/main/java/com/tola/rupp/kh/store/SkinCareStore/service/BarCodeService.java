package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Product;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.ProductBarcode;
import com.tola.rupp.kh.store.SkinCareStore.dto.BarCodeDto;

import java.util.List;
import java.util.UUID;

public interface BarCodeService {
    List<BarCodeDto> create(UUID productId, List<String> barcodes);
}