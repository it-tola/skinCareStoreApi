package com.tola.rupp.kh.store.SkinCareStore.Mapper;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.CartItem;
import com.tola.rupp.kh.store.SkinCareStore.dto.CardItemsDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface AddToCardMapper {

    AddToCardMapper INSTANCE = Mappers.getMapper(AddToCardMapper.class);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "cartId", source = "cart.id")
    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName",source = "product.name")
    @Mapping(target = "productDescription",source = "product.description")
    @Mapping(target = "salePrice",source = "product.salePrice")
    @Mapping(target = "thumbnail",source = "product.thumbnail")
    @Mapping(target = "quantity", source = "quantity")
    @Mapping(target = "availableStock",source = "product.availableStock")
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "updatedAt", source = "updatedAt")
    @Mapping(target = "isActive",source = "isActive")
    @Mapping(target = "userId", source = "cart.user.id")
    CardItemsDto toResponse(CartItem cartItem);
}
