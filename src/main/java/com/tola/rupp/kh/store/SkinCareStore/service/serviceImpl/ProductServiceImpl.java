package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.tola.rupp.kh.store.SkinCareStore.Repository.*;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.*;
import com.tola.rupp.kh.store.SkinCareStore.dto.ProductDto;
import com.tola.rupp.kh.store.SkinCareStore.exception.ResourceNotFoundException;
import com.tola.rupp.kh.store.SkinCareStore.service.ProductService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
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
    private final ColourRepository colourRepository;

    @Override
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public Product create(Product product) {

        Category category = findCategory(product);
        Brand brand = findBrand(product);
        Colour colour = findColour(product);

        product.setCategory(category);
        product.setBrand(brand);
        product.setColour(colour);
        product.setAvailableStock(Optional.ofNullable(product.getAvailableStock()).orElse(0));
        product.setIsActive(true);
        product.setCreatedAt(LocalDate.now());
        product.setUpdatedAt(LocalDate.now());
        return productRepository.save(product);
    }

    @Override
    @Transactional
    public Optional<ProductDto> getById(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found" + id));

        ProductDto build = ProductDto
                .builder()
                .id(product.getId())
                .name(product.getName())
                .availableStock(product.getAvailableStock())
                .salePrice(product.getSalePrice())
                .discountPrice(product.getDiscountPrice())
                .categoryName(product.getCategory().getName())
                .brandName(product.getBrand().getName())
                .barcode(product.getBarcode())
                .isActive(product.getIsActive())
                .description(product.getDescription())
                .thumbnail(product.getThumbnail())
                .brandId(product.getBrand().getId())
                .categoryId(product.getCategory().getId())
                .colourId(product.getColour().getId())
                .colourName(product.getColour().getName())
                .createdDate(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();

        return Optional.of(build);
    }

    @Override
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public Product update(UUID id, Product product) {

        Product findProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found" + id));

        Category category = findCategory(product);
        Brand brand = findBrand(product);
        Colour colour = findColour(product);

        findProduct.setDescription(product.getDescription());
        findProduct.setName(product.getName());
        findProduct.setBarcode(product.getBarcode());
        findProduct.setCategory(category);
        findProduct.setBrand(brand);
        findProduct.setColour(colour);
        findProduct.setAvailableStock(Optional.ofNullable(product.getAvailableStock())
                .orElse(findProduct.getAvailableStock()));
        findProduct.setSalePrice(product.getSalePrice());
        findProduct.setDiscountPrice(product.getDiscountPrice());
        findProduct.setThumbnail(product.getThumbnail());
        findProduct.setUpdatedAt(LocalDate.now());

        return productRepository.save(findProduct);

    }

    @Cacheable(
            value = "products",
            key = "'page:' + #pageable.pageNumber + ':size:' + #pageable.pageSize")
    @Transactional
    public List<ProductDto> getCachedContent(Pageable pageable) {
        return productRepository
                .findByIsActiveTrue(pageable)
                .map(p -> ProductDto.builder()
                        .id(p.getId())
                        .name(p.getName())
                        .availableStock(p.getAvailableStock())
                        .description(p.getDescription())
                        .thumbnail(p.getThumbnail())
                        .salePrice(p.getSalePrice())
                        .barcode(p.getBarcode())
                        .discountPrice(p.getDiscountPrice())
                        .brandId(p.getBrand().getId())
                        .brandName(p.getBrand().getName())
                        .colourId(p.getColour().getId())
                        .colourName(p.getColour().getName())
                        .categoryId(p.getCategory().getId())
                        .categoryName(p.getCategory().getName())
                        .isActive(p.getIsActive())
                        .createdDate(p.getCreatedAt())
                        .updatedAt(p.getUpdatedAt())
                        .build()
                )
                .getContent();
    }

    @Override
    public Page<ProductDto> getAll(Pageable pageable) {
        long total = productRepository.countByIsActiveTrue();
        List<ProductDto> content = getCachedContent(pageable);
        return new PageImpl<>(content, pageable, total);
    }

    @Override
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public List<Product> deleted (UUID id) {

        Product product = productRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found" + id));

        product.setIsActive(false);
        productRepository.save(product);

        return List.of(product);
    }

    private Category findCategory(Product product) {
        UUID categoryId = Optional.ofNullable(product)
                .map(Product::getCategory)
                .map(Category::getId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
    }

    private Brand findBrand(Product product) {
        UUID brandId = Optional.ofNullable(product)
                .map(Product::getBrand)
                .map(Brand::getId)
                .orElseThrow(() -> new ResourceNotFoundException("Brand not found"));

        return brandRepository.findById(brandId)
                .orElseThrow(() -> new ResourceNotFoundException("Brand not found"));
    }

    private Colour findColour(Product product) {
        UUID colourId = Optional.ofNullable(product)
                .map(Product::getColour)
                .map(Colour::getId)
                .orElseThrow(() -> new ResourceNotFoundException("Colour not found"));

        return colourRepository.findById(colourId)
                .orElseThrow(() -> new ResourceNotFoundException("Colour not found"));
    }

}
