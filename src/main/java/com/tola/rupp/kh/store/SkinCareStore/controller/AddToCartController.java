package com.tola.rupp.kh.store.SkinCareStore.controller;

import com.tola.rupp.kh.store.SkinCareStore.data.SingleResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.AddToCardDto;
import com.tola.rupp.kh.store.SkinCareStore.dto.CardItemsDto;
import com.tola.rupp.kh.store.SkinCareStore.service.AddToCartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/addToCart")
@RequiredArgsConstructor
public class AddToCartController {
    private final AddToCartService addToCartService;
    @PostMapping
    public ResponseEntity<SingleResponse<?>> addToCart(@RequestBody AddToCardDto dto) {
        addToCartService.addToCart(dto);
        return ResponseEntity.ok(SingleResponse.success("Added to cart successfully",null));
    }
    @GetMapping
    public ResponseEntity<SingleResponse<List<CardItemsDto>>> getData() {
        List<CardItemsDto> cartItems = addToCartService.getCartItems();
        return ResponseEntity.ok(SingleResponse.success("get successfully",cartItems));
    }
}
