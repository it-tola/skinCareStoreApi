package com.tola.rupp.kh.store.SkinCareStore.Mapper;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Addresses;
import com.tola.rupp.kh.store.SkinCareStore.dto.AddressDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface AddressMapper {

    AddressMapper INSTANCE = Mappers.getMapper(AddressMapper.class);

    @Mapping(target = "address",source = "address")
    @Mapping(target = "user.id", source = "userId")
    Addresses toEntity(AddressDto addressDto);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "address", source = "address")
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "uppdatedAt",source = "updatedAt")
    @Mapping(target = "userId", source = "user.id")
    AddressDto toresponse(Addresses addresses);
}
