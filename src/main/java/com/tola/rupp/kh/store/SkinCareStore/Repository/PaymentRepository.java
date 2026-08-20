package com.tola.rupp.kh.store.SkinCareStore.Repository;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Order;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    Optional<Payment> findByBakongMd5(String bakongMd5);

    Optional<Payment> findByTransactionReference(String transactionReference);

    List<Payment> findByOrderIdIn(Collection<UUID> orderIds);
    Optional<Payment> findByOrder(Order order);
}
