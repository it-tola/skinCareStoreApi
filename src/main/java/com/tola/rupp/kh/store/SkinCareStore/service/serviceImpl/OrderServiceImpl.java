package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.tola.rupp.kh.store.SkinCareStore.Mapper.OrderMapper;
import com.tola.rupp.kh.store.SkinCareStore.Repository.OrderItemDetailRepository;
import com.tola.rupp.kh.store.SkinCareStore.Repository.OrderRepository;
import com.tola.rupp.kh.store.SkinCareStore.Repository.ProductRepository;
import com.tola.rupp.kh.store.SkinCareStore.Repository.UserRepository;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.*;
import com.tola.rupp.kh.store.SkinCareStore.common.enums.OrderStatus;
import com.tola.rupp.kh.store.SkinCareStore.dto.OrderDto;
import com.tola.rupp.kh.store.SkinCareStore.dto.OrderItemDto;
import com.tola.rupp.kh.store.SkinCareStore.exception.ResourceNotFoundException;
import com.tola.rupp.kh.store.SkinCareStore.service.OrderService;
import com.tola.rupp.kh.store.SkinCareStore.util.GenerateCodeNumber;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemDetailRepository orderItemDetailRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final GenerateCodeNumber generateCodeNumber;
    private final OrderMapper orderMapper;

    @Override
    @Transactional
    public OrderDto orderProduct(OrderDto orderDto) {
        User user = userRepository
                .findById(orderDto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User"));

        Order order = new Order();
        order.setUser(user);
        order.setOrderStatus(OrderStatus.PENDING);
        order.setIsActive(true);
        order.setOrderNumber(generateCodeNumber.getCodeNumber());
        order.setCreatedAt(LocalDate.now());
        order.setUpdatedAt(LocalDate.now());
        order.setTotalAmount(BigDecimal.ZERO);

        Order savedOrder = orderRepository.save(order);

        List<OrderItemDetail> items = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemDto itemReq : orderDto.getOrderItems()) {
            Product product = productRepository
                    .findById(itemReq.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product"));

            int quantity = 1;
            BigDecimal lineTotal = product.getSalePrice()
                    .multiply(BigDecimal.valueOf(quantity));

            OrderItemId itemId = new OrderItemId(savedOrder.getId(), product.getId());

            OrderItemDetail detail = OrderItemDetail.builder()
                    .id(itemId)
                    .order(savedOrder)
                    .product(product)
                    .quantity(quantity)
                    .totalPrice(lineTotal)
                    .build();

            items.add(detail);
            totalAmount = totalAmount.add(lineTotal);
        }

        orderItemDetailRepository.saveAll(items);

        savedOrder.setTotalAmount(totalAmount);
        savedOrder.setOrderItemDetails(items);
        Order finalOrder = orderRepository.save(savedOrder);

        return orderMapper.toDto(finalOrder);
    }
}