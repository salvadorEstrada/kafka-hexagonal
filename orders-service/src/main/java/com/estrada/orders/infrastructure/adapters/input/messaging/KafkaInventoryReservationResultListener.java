package com.estrada.orders.infrastructure.adapters.input.messaging;

import com.estrada.orders.application.dto.InventoryReservationResult;
import com.estrada.orders.application.ports.input.HandleInventoryReservationResultUseCase;
import com.estrada.orders.infrastructure.adapters.input.messaging.dto.InventoryReservationResultEvent;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
@Component
public class KafkaInventoryReservationResultListener {
    private final ObjectMapper objectMapper;
    private final HandleInventoryReservationResultUseCase useCase;


    public KafkaInventoryReservationResultListener(ObjectMapper objectMapper, HandleInventoryReservationResultUseCase useCase) {
        this.objectMapper = objectMapper;
        this.useCase = useCase;
    }

    @RetryableTopic(
            attempts = "4",
            backOff = @BackOff(delay = 2000, multiplier = 2.0)
    )
    @KafkaListener(
            topics = "${orders.kafka.inventory-results-topic}",
            groupId = "${spring.kafka.consumer.group-id}"
    )

    public  void handle(String payload) throws Exception{
        InventoryReservationResultEvent event = objectMapper.readValue(payload, InventoryReservationResultEvent.class);

        useCase.execute(new InventoryReservationResult(
                event.orderId(),
                event.reserved(),
                event.reason()
        ));
    }

}
