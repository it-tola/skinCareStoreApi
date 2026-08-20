package com.tola.rupp.kh.store.SkinCareStore.controller;

import com.tola.rupp.kh.store.SkinCareStore.Mapper.FavoriteMapper;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Favorite;
import com.tola.rupp.kh.store.SkinCareStore.data.MultipleResponse;
import com.tola.rupp.kh.store.SkinCareStore.data.SingleResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.FavoriteDto;
import com.tola.rupp.kh.store.SkinCareStore.service.FavoriteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/favorite")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @PostMapping
    public ResponseEntity<SingleResponse<FavoriteDto>> create(@RequestBody @Valid FavoriteDto favoriteDto){
        Favorite entity = FavoriteMapper.mapperInstance.toEntity(favoriteDto);
        entity = favoriteService.create(entity);
        return ResponseEntity
                .ok(SingleResponse
                        .success("Add Favourite successfully",FavoriteMapper.mapperInstance.toDto(entity)));
    }

    @GetMapping
    public ResponseEntity<MultipleResponse<FavoriteDto>> retrievedFavouriteProducts(@RequestParam(defaultValue = "0") int page,
                                                                                          @RequestParam(defaultValue = "10") int size){
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        PageImpl<FavoriteDto> dtoPage = favoriteService.getAll(pageable);
        return ResponseEntity.ok(MultipleResponse.success("Product Favourite Successfully ..!",dtoPage));
    }

    @PatchMapping("{id}")
    public ResponseEntity<SingleResponse<?>> deleteById(@PathVariable UUID id){
        favoriteService.deleted(id);
        return ResponseEntity.ok(SingleResponse.success("UnFavourite Successfully",null));
    }
}
