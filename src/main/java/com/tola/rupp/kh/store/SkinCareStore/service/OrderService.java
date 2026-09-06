package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Order;
import com.tola.rupp.kh.store.SkinCareStore.dto.OrderDto;
import com.tola.rupp.kh.store.SkinCareStore.dto.ReportOrderDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface OrderService {
    OrderDto orderProduct(OrderDto orderDto);

    List<OrderDto> orderProducts(OrderDto orderDto);

    List<ReportOrderDto> getOrderReport();

    List<ReportOrderDto> findByUserOrderReport(UUID userId);

    Order updateStatusOrder(UUID id, Order order);
}
