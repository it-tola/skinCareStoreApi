package com.tola.rupp.kh.store.SkinCareStore.Repository;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.DeliverySetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DeliverySettingRepository extends JpaRepository<DeliverySetting, UUID> {
    List<DeliverySetting> findByIsActiveTrue();
}
