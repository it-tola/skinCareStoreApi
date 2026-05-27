package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.tola.rupp.kh.store.SkinCareStore.Mapper.CategoryMapper;
import com.tola.rupp.kh.store.SkinCareStore.Repository.CategoryRepository;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Category;
import com.tola.rupp.kh.store.SkinCareStore.dto.CategoryDto;
import com.tola.rupp.kh.store.SkinCareStore.exception.ResourceNotFoundException;
import com.tola.rupp.kh.store.SkinCareStore.service.CategoryService;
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
    public Category create(Category category) {
        category.setActive(true);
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
    public Category update(UUID id,Category category) {

        String message = "category id not found" + id;

        categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(message, HttpStatus.NOT_FOUND));

        CategoryDto categoryDto = CategoryDto.builder()
                .description(category.getDescription())
                .name(category.getName())
                .slug(category.getSlug())
                .updatedAt(LocalDate.now())
                .build();

        Category request = CategoryMapper.INSTANCE.toRequest(categoryDto);
        return categoryRepository.save(request);
    }

    @Override
    public Category delete(UUID id) {

        String message = "category id not found" + id;
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(message, HttpStatus.NOT_FOUND));

        category.setActive(false);

        return categoryRepository.save(category);
    }

    @Override
    public List<Category> findByActive(Boolean active) {
        List<Category> categories = categoryRepository.findByActive(active);
        if (categories.isEmpty()) {
            throw new ResourceNotFoundException("No categories found with status: " + active, HttpStatus.NOT_FOUND);
        }
        return categories;
    }
}
