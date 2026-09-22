package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.tola.rupp.kh.store.SkinCareStore.Repository.CategoryRepository;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Category;
import com.tola.rupp.kh.store.SkinCareStore.dto.CategoryDto;
import com.tola.rupp.kh.store.SkinCareStore.exception.ResourceNotFoundException;
import com.tola.rupp.kh.store.SkinCareStore.service.CategoryService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    @Override
    @Transactional
    @CacheEvict(value = "category", allEntries = true) // Clear Redis cache on create
    public Category create(Category category) {
        category.setIsActive(true);
        category.setCreatedAt(LocalDate.now());
        return categoryRepository.save(category);
    }

    @Override
    public Optional<Category> findById(UUID id) {
        String message = "category id not found " + id;
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(message));

        return Optional.of(category);
    }

    @Override
    @Transactional
    @CacheEvict(value = "category", allEntries = true) // Clear Redis cache on update
    public Category update(UUID id, Category category) {
        String message = "Category id not found " + id;

        Category existingCategory = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(message));

        existingCategory.setName(category.getName());
        existingCategory.setSlug(category.getSlug());
        existingCategory.setDescription(category.getDescription());

        if (category.getIsActive() != null) {
            existingCategory.setIsActive(category.getIsActive());
        }

        existingCategory.setUpdatedAt(LocalDate.now());

        return categoryRepository.save(existingCategory);
    }

    @Override
    @Transactional
    @CacheEvict(value = "category", allEntries = true) // Clear Redis cache on soft delete/toggle
    public Category delete(UUID id) {
        String message = "category id not found " + id;
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(message));

        category.setIsActive(!category.getIsActive());

        return categoryRepository.save(category);
    }

    @Override
    public List<Category> getAll() {
        return categoryRepository.findAll();
    }

    @Override
    @Cacheable(value = "category", key = "'active:' + #active")
    @Transactional(readOnly = true)
    public List<CategoryDto> findByActive(Boolean active) {
        List<Category> categories = categoryRepository.findByIsActive(active);
        if (categories.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No categories found with status: " + active
            );
        }
        return categories
                .stream()
                .map(c -> CategoryDto.builder()
                        .id(c.getId())
                        .name(c.getName())
                        .description(c.getDescription())
                        .slug(c.getSlug())
                        .createdAt(c.getCreatedAt())
                        .updatedAt(c.getUpdatedAt())
                        .isActive(c.getIsActive())
                        .build()
                )
                .toList();
    }
}