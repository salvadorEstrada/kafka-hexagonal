package com.estrada.inventory.infrastructure.adapters.input.messaging;

import com.estrada.inventory.application.dto.ReserveStockCommand;
import com.estrada.inventory.application.ports.input.ReserveStockUseCase;
import com.estrada.inventory.infrastructure.adapters.input.messaging.dto.InventoryReservationRequestedEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.stereotype.Component;

@Component
public class KafkaInventoryReservationListener {

    private final ObjectMapper objectMapper;
    private final ReserveStockUseCase reserveStockUseCase;

    public KafkaInventoryReservationListener(
            ObjectMapper objectMapper,
            ReserveStockUseCase reserveStockUseCase
    ) {
        this.objectMapper = objectMapper;
        this.reserveStockUseCase = reserveStockUseCase;
    }

    @RetryableTopic(
            attempts = "4",
            backOff = @BackOff(delay = 2000, multiplier = 2.0)
    )
    @KafkaListener(
            topics = "${inventory.kafka.reservation-requests-topic}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void handle(String payload) throws JsonProcessingException {
        if (payload == null || payload.isBlank()) {
            throw new IllegalArgumentException(
                    "El mensaje de reserva está vacío"
            );
        }

        InventoryReservationRequestedEvent event =
                objectMapper.readValue(
                        payload,
                        InventoryReservationRequestedEvent.class
                );

        if (event.items() == null || event.items().isEmpty()) {
            throw new IllegalArgumentException(
                    "La solicitud de reserva no contiene artículos"
            );
        }

        ReserveStockCommand command = new ReserveStockCommand(
                event.eventId(),
                event.orderId(),
                event.items().stream()
                        .map(item -> new ReserveStockCommand.Item(
                                item.sku(),
                                item.quantity()
                        ))
                        .toList()
        );

        reserveStockUseCase.execute(command);
    }
}

/*KafkaInventoryReservationListener ya no debe publicar directamente usando ReservationResultPublisherPort.
La operación de Aplicación reserva y escribe la respuesta Outbox; el scheduler se ocupa de Kafka.*/


