package com.estrada.orders.infrastructure.adapters.input.messaging;

import com.estrada.orders.application.dto.PaymentOutcomeResult;
import com.estrada.orders.application.ports.input.HandlePaymentOutcomeUseCase;
import com.estrada.orders.infrastructure.adapters.input.messaging.dto.PaymentOutcomeEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.stereotype.Component;

@Component
public class KafkaPaymentOutcomeListener {
    private final ObjectMapper objectMapper;
    private final HandlePaymentOutcomeUseCase useCase;

    public KafkaPaymentOutcomeListener(
            ObjectMapper objectMapper,
            HandlePaymentOutcomeUseCase useCase
    ) {
        this.objectMapper = objectMapper;
        this.useCase = useCase;
    }



    @RetryableTopic(
            attempts = "4",
            backOff = @BackOff(delay = 2000, multiplier = 2.0)
    )
    @KafkaListener(
            topics = "${orders.kafka.payment-results-topic}",
            groupId = "${spring.kafka.consumer.group-id}"
    )

    public void handle(String payload) throws Exception {
        if (payload == null || payload.isBlank()) {
            throw new IllegalArgumentException(
                    "El evento de resultado de pago está vacío"
            );
        }

        PaymentOutcomeEvent event = objectMapper.readValue(payload, PaymentOutcomeEvent.class);

        boolean succeeded = switch (event.status()) {
            case "SUCCEEDED" -> true;
            case "FAILED" -> false;
            default -> throw new IllegalArgumentException(
                    "Estado final de pago no reconocido: " + event.status()
            );
        };
        useCase.execute(new PaymentOutcomeResult(
                event.eventId(),
                event.orderId(),
                succeeded,
                event.failureReason()
        ));
    }

}


