package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Favorite;
import com.tola.rupp.kh.store.SkinCareStore.dto.FavoriteDto;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface FavoriteService {
    Favorite create(Favorite favorite);

    PageImpl<FavoriteDto> getAll(Pageable pageable);

    void deleted(UUID id);
}
