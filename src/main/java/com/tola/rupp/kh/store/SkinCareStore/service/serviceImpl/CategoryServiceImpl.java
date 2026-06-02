package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.tola.rupp.kh.store.SkinCareStore.Repository.CategoryRepository;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Category;
import com.tola.rupp.kh.store.SkinCareStore.dto.CategoryDto;
import com.tola.rupp.kh.store.SkinCareStore.exception.ResourceNotFoundException;
import com.tola.rupp.kh.store.SkinCareStore.service.CategoryService;
import org.springframework.cache.annotation.Cacheable;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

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
    public Category create(Category category) {
        category.setIsActive(true);
        category.setCreatedAt(LocalDate.now());
        return categoryRepository.save(category);
    }

    @Override
    public Optional<Category> findById(UUID id) {

        String message = "category id not found" + id;
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(message, HttpStatus.NOT_FOUND));

        return Optional.of(category);
    }

    @Override
    public Category update(UUID id, Category category) {

        String message = "Category id not found " + id;

        Category existingCategory = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(message, HttpStatus.NOT_FOUND));

        existingCategory.setName(category.getName());
        existingCategory.setSlug(category.getSlug());
        existingCategory.setDescription(category.getDescription());

        // only update when request has value
        if (category.getIsActive() != null) {
            existingCategory.setIsActive(category.getIsActive());
        }

        existingCategory.setUpdatedAt(LocalDate.now());

        return categoryRepository.save(existingCategory);
    }

    @Override
    public Category delete(UUID id) {

        String message = "category id not found" + id;
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(message, HttpStatus.NOT_FOUND));

        category.setIsActive(false);

        return categoryRepository.save(category);
    }

//    @Override
//    @Cacheable(value = "category", key = "'active:' + #active")
//    public List<Category> findByActive(Boolean active) {
//        List<Category> categories = categoryRepository.findByIsActive(true);
//        if (categories.isEmpty()) {
//            throw new ResourceNotFoundException("No categories found with status: " + active, HttpStatus.NOT_FOUND);
//        }
//        return categories;
//    }

    @Override
    @Cacheable(value = "category", key = "'active:' + #active")
    public List<CategoryDto> findByActive(Boolean active) {
        List<Category> categories = categoryRepository.findByIsActive(active);
        if (categories.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No categories found with status: " + active, HttpStatus.NOT_FOUND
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
