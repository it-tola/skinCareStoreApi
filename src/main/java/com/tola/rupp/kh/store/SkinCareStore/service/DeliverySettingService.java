package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.DeliverySetting;
import com.tola.rupp.kh.store.SkinCareStore.dto.DeliverySettingDto;

import java.util.List;
import java.util.UUID;

public interface DeliverySettingService {

    DeliverySetting createDeliverySetting(DeliverySetting deliverySetting);

    List<DeliverySetting> getDeliverySettings();

    List<DeliverySettingDto> getDeliverySettingsByIsActiveTrue();

    DeliverySetting updateStatusDeliverySetting(UUID id);
}
