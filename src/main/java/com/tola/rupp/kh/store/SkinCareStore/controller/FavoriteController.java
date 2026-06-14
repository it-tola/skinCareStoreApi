package com.tola.rupp.kh.store.SkinCareStore.controller;

import com.tola.rupp.kh.store.SkinCareStore.Mapper.FavoriteMapper;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Favorite;
import com.tola.rupp.kh.store.SkinCareStore.data.SingleResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.FavoriteDto;
import com.tola.rupp.kh.store.SkinCareStore.service.FavoriteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
