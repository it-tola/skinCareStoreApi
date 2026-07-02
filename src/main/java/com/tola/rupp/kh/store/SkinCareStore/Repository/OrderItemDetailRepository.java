package com.tola.rupp.kh.store.SkinCareStore.Repository;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.OrderItemDetail;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.OrderItemId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrderItemDetailRepository extends JpaRepository<OrderItemDetail, OrderItemId> {
    List<OrderItemDetail> findByIdOrderId(UUID orderId);
}