package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.tola.rupp.kh.store.SkinCareStore.Repository.FavoriteRepository;
import com.tola.rupp.kh.store.SkinCareStore.Repository.ProductRepository;
import com.tola.rupp.kh.store.SkinCareStore.Repository.UserRepository;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Favorite;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Product;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.User;
import com.tola.rupp.kh.store.SkinCareStore.dto.FavoriteDto;
import com.tola.rupp.kh.store.SkinCareStore.exception.ResourceNotFoundException;
import com.tola.rupp.kh.store.SkinCareStore.service.FavoriteService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {
    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    @Override
    public Favorite create(Favorite favorite) {
        User user = userRepository.findById(favorite.getUser().getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with: " + favorite.getUser().getId()));

        Product product = productRepository.findById(favorite.getProduct().getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with: " + favorite.getProduct().getId()));

        favorite.setUser(user);
        favorite.setProduct(product);
        favorite.setIsActive(true);
        return favoriteRepository.save(favorite);
    }

    @Cacheable(
            value = "favourite",
            key = "'page:' + #pageable.pageNumber + ':size:' + #pageable.pageSize")
    @Transactional
    public List<FavoriteDto> getCachedContent(Pageable pageable) {
        return favoriteRepository.findByIsActiveTrue(pageable)
                .map(p -> FavoriteDto
                        .builder()
                        .id(p.getId())
                        .productId(p.getProduct().getId())
                        .productName(p.getProduct().getName())
                        .productDescription(p.getProduct().getDescription())
                        .discountPrice(p.getProduct().getDiscountPrice())
                        .availableStock(p.getProduct().getAvailableStock())
                        .salePrice(p.getProduct().getSalePrice())
                        .thumbnail(p.getProduct().getThumbnail())
                        .userId(p.getUser().getId())
                        .build()
                )
                .getContent();
    }
    @Override
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public PageImpl<FavoriteDto> getAll(Pageable pageable) {
        long total = favoriteRepository.countByIsActiveTrue();
        List<FavoriteDto> content = getCachedContent(pageable);
        return new PageImpl<>(content, pageable, total);
    }

    @Override
    public void  deleted(UUID id) {
        Favorite favorite = favoriteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Favorite not found" + id));

        favorite.setIsActive(!favorite.getIsActive());
        favoriteRepository.save(favorite);
    }

}
