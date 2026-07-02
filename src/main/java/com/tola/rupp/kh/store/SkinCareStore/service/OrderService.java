package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Order;
import com.tola.rupp.kh.store.SkinCareStore.dto.OrderDto;

import java.util.List;

public interface OrderService {
    OrderDto orderProduct(OrderDto orderDto);

    List<OrderDto> orderProducts(OrderDto orderDto);
}
