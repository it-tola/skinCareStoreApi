package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.tola.rupp.kh.store.SkinCareStore.Mapper.DeliverySettingMapper;
import com.tola.rupp.kh.store.SkinCareStore.Repository.DeliverySettingRepository;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.DeliverySetting;
import com.tola.rupp.kh.store.SkinCareStore.dto.DeliverySettingDto;
import com.tola.rupp.kh.store.SkinCareStore.exception.ResourceNotFoundException;
import com.tola.rupp.kh.store.SkinCareStore.service.DeliverySettingService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DeliverySettingServiceImpl implements DeliverySettingService {
    private final DeliverySettingRepository deliverySettingRepository;
    private final DeliverySettingMapper deliverySettingMapper;
    @Override
    public DeliverySetting createDeliverySetting(DeliverySetting deliverySetting) {
        return deliverySettingRepository.save(deliverySetting) ;
    }

    @Override
    @Transactional
    public List<DeliverySetting> getDeliverySettings() {
        return deliverySettingRepository.findAll();
    }

    @Override
    @Transactional
    public List<DeliverySettingDto> getDeliverySettingsByIsActiveTrue() {
        return deliverySettingRepository
                .findByIsActiveTrue()
                .stream()
                .map(deliverySettingMapper::toResponse)
                .toList();
    }

    @Override
    public DeliverySetting updateStatusDeliverySetting(UUID id) {
        DeliverySetting deliverySetting = deliverySettingRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("deliverySetting"));
        deliverySetting.setIsActive(!deliverySetting.getIsActive());
        return deliverySettingRepository.save(deliverySetting);
    }
}
