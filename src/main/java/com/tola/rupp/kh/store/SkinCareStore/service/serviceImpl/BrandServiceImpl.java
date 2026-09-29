package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.tola.rupp.kh.store.SkinCareStore.Repository.BrandRepository;
import com.tola.rupp.kh.store.SkinCareStore.audit.annotation.Auditable;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Brand;
import com.tola.rupp.kh.store.SkinCareStore.common.enums.AuditActions;
import com.tola.rupp.kh.store.SkinCareStore.exception.ResourceNotFoundException;
import com.tola.rupp.kh.store.SkinCareStore.service.BrandService;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BrandServiceImpl implements BrandService {

    private final BrandRepository brandRepository;

    @Override
    @Transactional
    @Auditable(actions = AuditActions.CREATE, module = "BRAND", description = "Created Brand")
    public Brand create(Brand brand) {
        brand.setIsActive(true);
        brand.setCreatedAt(LocalDate.now());
        brand.setUpdatedAt(LocalDate.now());
        return brandRepository.save(brand);
    }

    @Override
    public List<Brand> findAll(Boolean isActive) {
        return brandRepository.findByIsActive(true);
    }

    @Override
    public Optional<Brand> findById(@NonNull UUID id) throws ResourceNotFoundException {
        String message = "Not Found Brand with id: " + id;
        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(message));
        return Optional.of(brand);
    }

    @Override
    @Transactional
    @Auditable(actions = AuditActions.UPDATE, module = "BRAND", description = "Updated Brand")
    public Brand update(UUID id, Brand brand) {
        String message = "Not Found Brand with id: " + id;
        Brand existing = brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(message));

        existing.setName(brand.getName());
        existing.setSlug(brand.getSlug());
        existing.setUpdatedAt(LocalDate.now());

        return brandRepository.save(existing);
    }

    @Override
    @Transactional
    @Auditable(actions = AuditActions.DELETE, module = "BRAND", description = "Deleted Brand")
    public void delete(UUID id) {
        brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Brand with id: " + id));

        brandRepository.deleteById(id);
    }
}
