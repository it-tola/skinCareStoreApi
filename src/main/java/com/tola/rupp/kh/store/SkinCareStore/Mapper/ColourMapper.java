package com.tola.rupp.kh.store.SkinCareStore.Mapper;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Colour;
import com.tola.rupp.kh.store.SkinCareStore.dto.ColourDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface ColourMapper {

    ColourMapper INSTANCE = Mappers.getMapper(ColourMapper.class);

    @Mapping(target = "name",source = "name")
    Colour toEntity(ColourDto colourDto);

    @Mapping(target = "id",source = "id")
    @Mapping(target = "name",source = "name")
    @Mapping(target = "isActive",source = "isActive")
    @Mapping(target = "createdAt",source = "createdAt")
    @Mapping(target = "updatedAt",source = "updatedAt")
    ColourDto toDto(Colour colour);

}
