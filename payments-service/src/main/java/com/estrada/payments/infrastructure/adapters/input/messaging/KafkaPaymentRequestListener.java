package com.estrada.payments.infrastructure.adapters.input.messaging;

import com.estrada.payments.application.dto.ProcessPaymentCommand;
import com.estrada.payments.application.ports.input.ProcessPaymentUseCase;
import com.estrada.payments.infrastructure.adapters.input.messaging.dto.PaymentRequestedEvent;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;

@Component
public class KafkaPaymentRequestListener {
    private final ObjectMapper objectMapper;
    private final ProcessPaymentUseCase processPaymentUseCase;

    public KafkaPaymentRequestListener(ObjectMapper objectMapper, ProcessPaymentUseCase processPaymentUseCase) {
        this.objectMapper = objectMapper;
        this.processPaymentUseCase = processPaymentUseCase;
    }

    @RetryableTopic(
            attempts = "4",
            backOff = @BackOff(delay = 2000, multiplier = 2.0)
    )

    @KafkaListener(
            topics = "${payments.kafka.payment-requests-topic}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void handle(String payload) throws Exception {
        PaymentRequestedEvent event =
                objectMapper.readValue(payload, PaymentRequestedEvent.class);

        processPaymentUseCase.execute(new ProcessPaymentCommand(
                event.orderId(),
                event.amount(),
                event.currency()
        ));
    }
}
