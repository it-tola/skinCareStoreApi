package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Order;

import java.util.List;

public interface OrderService {
    List<Order> orderProduct(Order order);
}
