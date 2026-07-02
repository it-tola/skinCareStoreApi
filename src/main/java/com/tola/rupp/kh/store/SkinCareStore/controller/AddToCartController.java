package com.tola.rupp.kh.store.SkinCareStore.controller;

import com.tola.rupp.kh.store.SkinCareStore.data.SingleResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.AddToCardDto;
import com.tola.rupp.kh.store.SkinCareStore.dto.CardItemsDto;
import com.tola.rupp.kh.store.SkinCareStore.service.AddToCartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/addToCart")
@RequiredArgsConstructor
public class AddToCartController {
    private final AddToCartService addToCartService;
    @PostMapping
    public ResponseEntity<SingleResponse<?>> addToCart(@RequestBody AddToCardDto dto) {
        addToCartService.addToCart(dto);
        return ResponseEntity
                .ok(SingleResponse
                        .success("Added to cart successfully",null));
    }
    @GetMapping("/{id}")
    public ResponseEntity<SingleResponse<List<CardItemsDto>>> getData(@PathVariable UUID id) {
        return ResponseEntity
                .ok(SingleResponse
                        .success("get successfully", addToCartService.getCartItems(id)));
    }
}
