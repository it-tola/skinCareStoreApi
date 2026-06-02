package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Brand;
import com.tola.rupp.kh.store.SkinCareStore.exception.ResourceNotFoundException;
import lombok.NonNull;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BrandService {
    Brand create(Brand brand);

    List<Brand> findAll(Boolean isActive);

    Optional<Brand> findById(@NonNull UUID id) throws ResourceNotFoundException;

    Brand update(UUID id, Brand brand);

    void delete(UUID id);
}
