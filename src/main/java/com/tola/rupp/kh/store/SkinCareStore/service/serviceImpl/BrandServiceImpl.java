package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.tola.rupp.kh.store.SkinCareStore.Repository.BrandRepository;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Brand;
import com.tola.rupp.kh.store.SkinCareStore.exception.ResourceNotFoundException;
import com.tola.rupp.kh.store.SkinCareStore.service.BrandService;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BrandServiceImpl implements BrandService {

    private final BrandRepository brandRepository;
    @Override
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
                .orElseThrow(() -> new ResourceNotFoundException(message, HttpStatus.NOT_FOUND));
        return Optional.of(brand);
    }

    @Override
    public Brand update(UUID id, Brand brand) {

        String message = "Not Found Brand with id: " + id;
        brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(message, HttpStatus.NOT_FOUND));

        brand.setName(brand.getName());
        brand.setSlug(brand.getSlug());
        brand.setUpdatedAt(LocalDate.now());

        return brandRepository.save(brand);
    }

    @Override
    public void delete(UUID id) {

        brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Brand with id: " + id, HttpStatus.NOT_FOUND));

        brandRepository.deleteById(id);
    }


}
