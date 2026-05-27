package com.tola.rupp.kh.store.SkinCareStore.Mapper;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Product;
import com.tola.rupp.kh.store.SkinCareStore.dto.ProductDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
@Mapper(componentModel = "spring")
public interface ProductMapper {

    ProductMapper INSTANCE = Mappers.getMapper(ProductMapper.class);

    @Mapping(target = "name",source = "name")
    @Mapping(target = "slug",source = "slug")
    @Mapping(target = "description",source = "description")
    @Mapping(target = "importPrice",source = "importPrice")
    @Mapping(target = "brand.id",source = "brandId")
    @Mapping(target = "category.id",source = "categoryId")
    Product toRequest(ProductDto productDto);

    @Mapping(target = "id",source = "id")
    @Mapping(target = "name",source = "name")
    @Mapping(target = "slug",source = "slug")
    @Mapping(target = "importPrice",source = "importPrice")
    @Mapping(target = "description",source = "description")
    @Mapping(target = "brandId",source = "brand.id")
    @Mapping(target = "categoryId",source = "category.id")
    @Mapping(target = "isDeleted",source = "isDeleted")
    @Mapping(target = "createdDate",source = "createdAt")
    @Mapping(target = "updatedAt",source = "updatedAt")
    @Mapping(target = "brandName",source = "brand.name")
    @Mapping(target = "categoryName",source = "category.name")
    @Mapping(target = "salePrice",source = "salePrice")
    ProductDto toResponse(Product product);
}
