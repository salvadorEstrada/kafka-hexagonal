package com.estrada.inventory.infrastructure.adapters.input.messaging;

import com.estrada.inventory.application.dto.ReleaseReservedStockCommand;
import com.estrada.inventory.application.ports.input.ReleaseReservedStockUseCase;
import com.estrada.inventory.infrastructure.adapters.input.messaging.dto.InventoryReleaseRequestedEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.stereotype.Component;

@Component
public class KafkaInventoryReleaseListener {

    private final ObjectMapper objectMapper;
    private final ReleaseReservedStockUseCase releaseReservedStockUseCase;

    public KafkaInventoryReleaseListener(
            ObjectMapper objectMapper,
            ReleaseReservedStockUseCase releaseReservedStockUseCase
    ) {
        this.objectMapper = objectMapper;
        this.releaseReservedStockUseCase = releaseReservedStockUseCase;
    }

    @RetryableTopic(
            attempts = "4",
            backOff = @BackOff(delay = 2000, multiplier = 2.0)
    )
    @KafkaListener(
            topics = "${inventory.kafka.release-requests-topic}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void handle(String payload) throws JsonProcessingException {
        if (payload == null || payload.isBlank()) {
            throw new IllegalArgumentException(
                    "El evento de liberación de inventario está vacío"
            );
        }

        InventoryReleaseRequestedEvent event =
                objectMapper.readValue(
                        payload,
                        InventoryReleaseRequestedEvent.class
                );

        releaseReservedStockUseCase.execute(
                new ReleaseReservedStockCommand(
                        event.eventId(),
                        event.orderId()
                )
        );
    }
}
