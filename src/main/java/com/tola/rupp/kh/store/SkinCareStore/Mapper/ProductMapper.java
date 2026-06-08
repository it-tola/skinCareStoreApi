package com.tola.rupp.kh.store.SkinCareStore.Mapper;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Colour;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Product;
import com.tola.rupp.kh.store.SkinCareStore.dto.ProductDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    ProductMapper INSTANCE = Mappers.getMapper(ProductMapper.class);

    @Mapping(target = "name",source = "name")
    @Mapping(target = "description",source = "description")
    @Mapping(target = "barcode",source = "barcode")
    @Mapping(target = "availableStock",source = "availableStock")
    @Mapping(target = "salePrice",source = "salePrice")
    @Mapping(target = "discountPrice",source = "discountPrice")
    @Mapping(target = "thumbnail",source = "thumbnail")
    @Mapping(target = "brand.id",source = "brandId")
    @Mapping(target = "colours", source = "colourIds")
    @Mapping(target = "category.id",source = "categoryId")
    @Mapping(target = "createdAt", ignore = true)
    Product toRequest(ProductDto productDto);

    @Mapping(target = "id",source = "id")
    @Mapping(target = "name",source = "name")
    @Mapping(target = "availableStock",source = "availableStock")
    @Mapping(target = "description",source = "description")
    @Mapping(target = "thumbnail",source = "thumbnail")
    @Mapping(target = "salePrice",source = "salePrice")
    @Mapping(target = "discountPrice",source = "discountPrice")
    @Mapping(target = "barcode",source = "barcode")
    @Mapping(target = "isActive",source = "isActive")
    @Mapping(target = "createdDate",source = "createdAt")
    @Mapping(target = "updatedAt",source = "updatedAt")
    @Mapping(target = "brandId",source = "brand.id")
    @Mapping(target = "brandName",source = "brand.name")
    @Mapping(target = "categoryId",source = "category.id")
    @Mapping(target = "categoryName",source = "category.name")
    @Mapping(target = "colourIds", expression = "java(mapColourIds(product))")
    @Mapping(target = "colourNames", expression = "java(mapColourNames(product))")
    ProductDto toResponse(Product product);

    default Colour mapColour(UUID colourId) {
        if (colourId == null) {
            return null;
        }
        Colour colour = new Colour();
        colour.setId(colourId);
        return colour;
    }

    default List<UUID> mapColourIds(Product product) {
        if (product == null || product.getColours() == null) {
            return Collections.emptyList();
        }
        return product.getColours()
                .stream()
                .map(Colour::getId)
                .toList();
    }

    default List<String> mapColourNames(Product product) {
        if (product == null || product.getColours() == null) {
            return Collections.emptyList();
        }
        return product.getColours()
                .stream()
                .map(Colour::getName)
                .toList();
    }
}
