package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Supplier;
import com.tola.rupp.kh.store.SkinCareStore.dto.SupplierDto;

import java.util.List;

public interface SupplierService {

    Supplier create(Supplier supplier);

    List<SupplierDto> getAll();
}
