package com.tola.rupp.kh.store.SkinCareStore.Mapper;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.ProductImportHistory;
import com.tola.rupp.kh.store.SkinCareStore.dto.ProductImportHistoryDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductImportHistoryMapper {
    @Mapping(target = "stockQuantity",source = "stockQuantity")
    @Mapping(target = "importPrice",source = "importPrice")
    @Mapping(target = "supplier.id",source = "supplierId")
    @Mapping(target = "product.id",source = "productId")
//    @Mapping(target = "createdAt", ignore = true)
//    @Mapping(target = "updatedAt", ignore = true)
    ProductImportHistory toEntity(ProductImportHistoryDto productImportHistoryDto);

    @Mapping(target = "id",source = "id")
    @Mapping(source = "supplier.id", target = "supplierId")
    @Mapping(target = "stockQuantity",source = "stockQuantity")
    @Mapping(target = "importPrice",source = "importPrice")
    @Mapping(source = "supplier.supplierName",target = "supplierName")
    @Mapping(source = "product.id",target = "productId")
    @Mapping(source = "product.name",target = "productName")
    @Mapping(source = "supplier.supplierPhoneNumber",target = "supplierPhoneNumber")
    @Mapping(target = "isActive",source = "isActive")
    @Mapping(source = "supplier.supplierGender",target = "supplierGender")
    @Mapping(target = "createdAt",source = "createdAt")
    @Mapping(target = "updatedAt",source = "updatedAt")
    ProductImportHistoryDto toResponse(ProductImportHistory productImportHistory);
}
