package com.tola.rupp.kh.store.SkinCareStore.Mapper;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Brand;
import com.tola.rupp.kh.store.SkinCareStore.dto.BrandDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface BrandMapper {

    BrandMapper INSTANCE = Mappers.getMapper(BrandMapper.class);

    @Mapping(target = "name", source = "name")
    @Mapping(target = "slug",source = "slug")
    @Mapping(target = "description",source = "description")
    Brand toRequest(BrandDto brandDto);

    @Mapping(target = "id",source = "id")
    @Mapping(target = "name",source = "name")
    @Mapping(target = "slug",source = "slug")
    @Mapping(target = "isDeleted",source = "isDeleted")
    @Mapping(target = "description",source = "description")
    @Mapping(target = "createdAt",source = "createdAt")
    @Mapping(target = "updatedAt",source = "updatedAt")
    BrandDto toResponse(Brand brand);

}
