package com.tola.rupp.kh.store.SkinCareStore.Mapper;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Supplier;
import com.tola.rupp.kh.store.SkinCareStore.dto.SupplierDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface SupplierMapper {
    SupplierMapper INSTANCE = Mappers.getMapper(SupplierMapper.class);

    @Mapping(target = "supplierName",source = "supplierName")
    @Mapping(target = "supplierGender",source = "supplierGender")
    @Mapping(target = "supplierPhoneNumber",source = "supplierPhoneNumber")
    Supplier toRequest(SupplierDto supplierDto);

    @Mapping(target = "id",source = "id")
    @Mapping(target = "supplierPhoneNumber",source = "supplierPhoneNumber")
    @Mapping(target = "supplierGender",source = "supplierGender")
    @Mapping(target = "supplierName",source = "supplierName")
    @Mapping(target = "createdAt",source = "createdAt")
    @Mapping(target = "isActive",source = "isActive")
    @Mapping(target = "updatedAt",source = "updatedAt")
    SupplierDto toResponse(Supplier supplier);
}
