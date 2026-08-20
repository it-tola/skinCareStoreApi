package com.tola.rupp.kh.store.SkinCareStore.Mapper;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.DeliverySetting;
import com.tola.rupp.kh.store.SkinCareStore.dto.DeliverySettingDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DeliverySettingMapper {

    @Mapping(target = "settingKey",source = "settingKey")
    @Mapping(target = "settingValue",source = "settingValue")
    @Mapping(target = "isActive",source = "isActive", defaultValue = "true")
    DeliverySetting toEntity(DeliverySettingDto deliverySettingDto);

    @Mapping(target = "id",source = "id")
    @Mapping(target = "settingKey",source = "settingKey")
    @Mapping(target = "settingValue",source = "settingValue")
    @Mapping(target = "isActive",source = "isActive")
    @Mapping(target = "createdAt",source = "createdAt")
    @Mapping(target = "updatedAt",source = "updatedAt")
    DeliverySettingDto toResponse(DeliverySetting deliverySetting);
}
