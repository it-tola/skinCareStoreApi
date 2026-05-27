package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.tola.rupp.kh.store.SkinCareStore.Mapper.ProductMapper;
import com.tola.rupp.kh.store.SkinCareStore.Repository.BrandRepository;
import com.tola.rupp.kh.store.SkinCareStore.Repository.CategoryRepository;
import com.tola.rupp.kh.store.SkinCareStore.Repository.ProductRepository;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Brand;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Category;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Product;
import com.tola.rupp.kh.store.SkinCareStore.dto.ProductDto;
import com.tola.rupp.kh.store.SkinCareStore.exception.ResourceNotFoundException;
import com.tola.rupp.kh.store.SkinCareStore.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;

    @Override
    public Product create(Product product) {

        Category category = categoryRepository.findById(product.getCategory()
                .getId()).orElseThrow(() -> new ResourceNotFoundException("Category not found" + product.getCategory().getId()));

        Brand brand = brandRepository.findById(product.getBrand().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Brand not found" + product.getBrand().getId()));

        ProductDto productDto = ProductDto.builder()
                .name(product.getName())
                .slug(product.getSlug())
                .description(product.getDescription())
                .categoryId(category.getId())
                .brandId(brand.getId())
                .importPrice(product.getImportPrice())
                .isDeleted(true)
                .createdDate(LocalDate.now())
                .build();

        Product request = ProductMapper.INSTANCE.toRequest(productDto);

        return productRepository.save(request);
    }

    @Override
    public Optional<Product> getById(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found" + id));
        return Optional.of(product);
    }

    @Override
    public Product update(UUID id, Product product) {

        Product findProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found" + id));

        ProductDto productDto = ProductDto
                .builder()
                .name(product.getName())
                .slug(product.getSlug())
                .description(product.getDescription())
                .salePrice(product.getSalePrice())
                .categoryId(product.getCategory().getId())
                .brandId(product.getBrand().getId())
                .updatedAt(LocalDate.now())
                .build();

        Product request = ProductMapper.INSTANCE.toRequest(productDto);

        return productRepository.save(request);
    }

    @Override
    public List<Product> findByIsDeletedTrue(Boolean isDeleted) {
        return productRepository.findByIsDeletedTrue(true);
    }


}
