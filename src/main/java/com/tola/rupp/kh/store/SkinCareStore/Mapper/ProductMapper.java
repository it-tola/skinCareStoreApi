package com.tola.rupp.kh.store.SkinCareStore.Mapper;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Product;
import com.tola.rupp.kh.store.SkinCareStore.dto.ProductDto;
import com.tola.rupp.kh.store.SkinCareStore.service.ColourService;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
@Mapper(componentModel = "spring",uses = {ColourService.class})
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
    @Mapping(target = "colour.id",source = "colourId")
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
    @Mapping(target = "colourId",source = "colour.id")
    @Mapping(target = "colourName",source = "colour.name")
    ProductDto toResponse(Product product);
}
