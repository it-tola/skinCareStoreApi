package com.tola.rupp.kh.store.SkinCareStore.RepositoryTest;


import com.tola.rupp.kh.store.SkinCareStore.Repository.PayMentMethodRepository;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.PaymentMethod;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Slice test for PayMentMethodRepository using @DataJpaTest.
 * Boots only the JPA layer with an embedded/test datasource; each test
 * runs in its own transaction that is rolled back afterward.
 * <p>
 * NOTE: PaymentMethod is assumed to have a no-arg constructor and a
 * setPaymentMethod(String) setter matching the findByPaymentMethod query.
 * Adjust setUp()/newPaymentMethod() if your entity has more required fields.
 */
@DataJpaTest
@ActiveProfiles("test")
class PayMentMethodRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private PayMentMethodRepository paymentMethodRepository;

    private PaymentMethod newPaymentMethod(String name) {
        PaymentMethod pm = new PaymentMethod();
        pm.setPaymentMethod(name);
        // TODO: set any other required non-null fields here
        return pm;
    }

    @BeforeEach
    void setUp() {
        entityManager.persistAndFlush(newPaymentMethod("KHQR"));
        entityManager.persistAndFlush(newPaymentMethod("CASH_ON_DELIVERY"));
    }

    @Test
    void findByPaymentMethod_returnsMatch_whenExists() {
        Optional<PaymentMethod> result = paymentMethodRepository.findByPaymentMethod("KHQR");

        assertThat(result).isPresent();
        assertThat(result.get().getPaymentMethod()).isEqualTo("KHQR");
    }

    @Test
    void findByPaymentMethod_returnsEmpty_whenNotExists() {
        Optional<PaymentMethod> result = paymentMethodRepository.findByPaymentMethod("BANK_TRANSFER");

        assertThat(result).isEmpty();
    }

    @Test
    void findByPaymentMethod_isCaseSensitiveByDefault() {
        Optional<PaymentMethod> result = paymentMethodRepository.findByPaymentMethod("khqr");
        assertThat(result).isEmpty();
    }

    @Test
    void save_persistsNewPaymentMethod() {
        PaymentMethod saved = paymentMethodRepository.save(newPaymentMethod("WING"));

        assertThat(saved.getId()).isNotNull();
        assertThat(paymentMethodRepository.findByPaymentMethod("WING")).isPresent();
    }
}