package com.estrada.payments.infrastructure.adapters.output.persistence;

import com.estrada.payments.application.ports.output.PaymentRepositoryPort;
import com.estrada.payments.domain.model.Payment;
import com.estrada.payments.infrastructure.adapters.output.persistence.mapper.PaymentPersistenceMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;
@Component
public class PaymentPersistenceAdapter implements PaymentRepositoryPort {
    private final JpaPaymentRepository repository;
    private final PaymentPersistenceMapper mapper;

    public PaymentPersistenceAdapter(JpaPaymentRepository repository, PaymentPersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }


    @Override
    public Optional<Payment> findByOrderId(String orderId) {
        return repository.findByOrderId(orderId)
                .map(mapper::toDomain);
    }

    @Override
    public Payment save(Payment payment) {
        PaymentEntity savedEntity = repository.save(mapper.toEntity(payment));
        return mapper.toDomain(savedEntity);
    }
}
