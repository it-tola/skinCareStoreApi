package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Cart;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.CartItem;
import com.tola.rupp.kh.store.SkinCareStore.dto.AddToCardDto;
import com.tola.rupp.kh.store.SkinCareStore.dto.CardItemsDto;

import java.util.List;
import java.util.UUID;

public interface AddToCartService {

    void addToCart(AddToCardDto addToCardDto);
    List<CardItemsDto> getCartItems(UUID userId);
}
