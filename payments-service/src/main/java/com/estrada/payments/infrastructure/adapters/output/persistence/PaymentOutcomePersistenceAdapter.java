package com.estrada.payments.infrastructure.adapters.output.persistence;

import com.estrada.payments.application.dto.PaymentOutcomeEvent;
import com.estrada.payments.application.dto.PaymentResult;
import com.estrada.payments.application.ports.output.PaymentOutcomePort;
import com.estrada.payments.application.ports.output.PaymentRepositoryPort;
import com.estrada.payments.domain.model.Payment;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;
@Component
public class PaymentOutcomePersistenceAdapter implements PaymentOutcomePort {
    private final PaymentRepositoryPort paymentRepository;
    private final PaymentOutboxJpaRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public PaymentOutcomePersistenceAdapter(PaymentRepositoryPort paymentRepository, PaymentOutboxJpaRepository outboxRepository, ObjectMapper objectMapper) {
        this.paymentRepository = paymentRepository;
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public void savePaymentAndEnqueueResult(Payment payment, PaymentOutcomeEvent event) {
        paymentRepository.save(payment);
        try{
            String payload = objectMapper.writeValueAsString(event);

            outboxRepository.save(new PaymentOutboxEntity(
                    UUID.fromString(event.eventId()),
                    event.orderId(),
                    "PaymentResult",
                    payload,
                    Instant.now()
            ));
        }catch(JacksonException exception){
            throw new IllegalStateException("No se pudo serializar el resultado del pago para el outbox", exception);
        }
    }
}
