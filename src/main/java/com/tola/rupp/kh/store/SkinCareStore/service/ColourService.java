package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Colour;
import com.tola.rupp.kh.store.SkinCareStore.dto.ColourDto;

import java.util.List;
import java.util.UUID;

public interface ColourService {

    Colour create(Colour colour);

    Colour findById(UUID id);

    List<ColourDto> getAll();

    Colour update(UUID id, Colour colour);

    void delete(UUID id);
}
