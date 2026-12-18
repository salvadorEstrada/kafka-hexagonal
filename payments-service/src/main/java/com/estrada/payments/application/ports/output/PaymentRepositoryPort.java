package com.estrada.payments.application.ports.output;

import com.estrada.payments.domain.model.Payment;

import java.util.Optional;

public interface PaymentRepositoryPort {
    Optional<Payment> findByOrderId(String orderId);
    Payment save(Payment payment);
}
