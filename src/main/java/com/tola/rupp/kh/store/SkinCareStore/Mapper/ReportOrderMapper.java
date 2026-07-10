package com.tola.rupp.kh.store.SkinCareStore.Mapper;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.*;
import com.tola.rupp.kh.store.SkinCareStore.dto.ReportOrderDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReportOrderMapper {

    @Mapping(target = "orderId", source = "order.id")
    @Mapping(target = "orderNumber", source = "order.orderNumber")
    @Mapping(target = "orderStatus", expression = "java(order.getOrderStatus().name())")
    @Mapping(target = "userId", source = "order.user.id")
    @Mapping(target = "username", expression = "java(order.getUser().getFirstName() + \" \" + order.getUser().getLastName())")
    @Mapping(target = "orderDate", source = "order.createdAt")

    @Mapping(target = "productId", source = "item.product.id")
    @Mapping(target = "productName", source = "item.product.name")
    @Mapping(target = "imageUrl", source = "item.product.thumbnail")
    @Mapping(target = "quantity", source = "item.quantity")
    @Mapping(target = "totalPrice", source = "item.totalPrice")

    @Mapping(target = "paymentStatus", expression = "java(payment != null ? payment.getStatus().name() : null)")
    @Mapping(target = "paymentMethodId", expression = "java(payment != null && payment.getPaymentMethod() != null ? payment.getPaymentMethod().getId() : null)")
    @Mapping(target = "paymentMethodName", expression = "java(payment != null && payment.getPaymentMethod() != null ? payment.getPaymentMethod().getPaymentMethod() : null)")
//    @Mapping(target = "paymentMethodId", expression = "java(payment != null && payment.getPaymentMethod() != null ? payment.getPaymentMethod().getId() : null)")
//    @Mapping(target = "paymentMethodName", expression = "java(payment != null && payment.getPaymentMethod() != null ? payment.getPaymentMethod().getName() : null)")
    ReportOrderDto toDto(Order order, OrderItemDetail item, Payment payment, PaymentMethod paymentMethod);
}