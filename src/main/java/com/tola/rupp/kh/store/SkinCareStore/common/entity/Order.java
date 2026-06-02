package com.tola.rupp.kh.store.SkinCareStore.common.entity;

import com.tola.rupp.kh.store.SkinCareStore.common.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(
        name = "tbl_orders",
        indexes = {
                @Index(name = "idx_order_number", columnList = "orderNumber"),
                @Index(name = "idx_order_user", columnList = "user_id")})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "order_id")
    private UUID id;

    @Column(nullable = false, unique = true,name = "order_number")
    private String orderNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false, precision = 12, scale = 2,name = "sub_total")
    private BigDecimal subtotal;

    @Column(nullable = false, precision = 12, scale = 2,name = "shipping_free")
    private BigDecimal shippingFee;

    @Column(nullable = false, precision = 12, scale = 2,name = "total_amount")
    private BigDecimal totalAmount;

    @Column(nullable = false,name = "customer_name")
    private String customerName;

    @Column(nullable = false,name = "customer_phone")
    private String customerPhone;

    @Column(columnDefinition = "TEXT",name = "shipping_address")
    private String shippingAddress;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;
}
