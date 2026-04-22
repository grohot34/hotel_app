package ru.ris.hotelapp.infrastructure.persistence.jpa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.PaymentEntity;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<PaymentEntity, Long> {

    Optional<PaymentEntity> findByStripeCheckoutSessionId(String stripeCheckoutSessionId);
}
