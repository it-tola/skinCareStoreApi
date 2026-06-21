package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Category;
import com.tola.rupp.kh.store.SkinCareStore.dto.CategoryDto;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryService {

    Category create(Category category);

    Optional<Category> findById(UUID id);

    Category update(UUID id,Category category);

    Category delete(UUID id);

//    List<Category> findByActive(Boolean active);

    List<Category> getAll();

    List<CategoryDto> findByActive(Boolean active);

}
