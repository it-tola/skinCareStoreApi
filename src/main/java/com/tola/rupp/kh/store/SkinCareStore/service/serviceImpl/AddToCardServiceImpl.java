package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.tola.rupp.kh.store.SkinCareStore.Mapper.AddToCardMapper;
import com.tola.rupp.kh.store.SkinCareStore.Repository.CardItemDetailRepository;
import com.tola.rupp.kh.store.SkinCareStore.Repository.CardRepository;
import com.tola.rupp.kh.store.SkinCareStore.Repository.ProductRepository;
import com.tola.rupp.kh.store.SkinCareStore.Repository.UserRepository;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Cart;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.CartItem;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Product;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.User;
import com.tola.rupp.kh.store.SkinCareStore.dto.AddToCardDto;
import com.tola.rupp.kh.store.SkinCareStore.dto.CardItemsDto;
import com.tola.rupp.kh.store.SkinCareStore.service.AddToCartService;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@ToString
public class AddToCardServiceImpl implements AddToCartService {
    private final CardRepository cardRepository;
    private final CardItemDetailRepository cardItemDetailRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    @Override
    public void addToCart( AddToCardDto addToCardDto) {
        User user = userRepository
                .findById(addToCardDto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Product product = productRepository
                .findById(addToCardDto
                        .getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Cart cart = cardRepository.findByUser(user)
                .orElseGet(() -> {Cart card = Cart
                            .builder()
                            .user(user)
                            .build();
                    return cardRepository.save(card);
                });

        Optional<CartItem> andProduct = cardItemDetailRepository
                .findByCartAndProduct(cart, product);

        CartItem cartItem;
        if(andProduct.isPresent()) {
            cartItem = andProduct.get();
            cartItem.setQuantity(cartItem.getQuantity() + addToCardDto.getQuantity());
            cartItem.setIsActive(true);
            cartItem.setCreatedAt(LocalDate.now());
            cartItem.setUpdatedAt(LocalDate.now());
        }else {
            cartItem = CartItem
                    .builder()
                    .cart(cart)
                    .product(product)
                    .quantity(addToCardDto.getQuantity())
                    .build();

        }
        cardItemDetailRepository.save(cartItem);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CardItemsDto> getCartItems(UUID userId) {

        return cardItemDetailRepository.findByCart_User_Id(userId)
                .stream()
                .map(AddToCardMapper.INSTANCE::toResponse)
                .toList();
    }

}
