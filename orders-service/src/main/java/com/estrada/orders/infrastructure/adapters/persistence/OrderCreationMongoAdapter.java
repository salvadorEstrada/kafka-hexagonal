package com.estrada.orders.infrastructure.adapters.persistence;

import com.estrada.orders.application.dto.ReserveInventoryCommand;
import com.estrada.orders.application.ports.output.OrderCreationPort;
import com.estrada.orders.domain.model.Order;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.estrada.orders.infrastructure.adapters.output.messaging.dto.InventoryReservationRequestedEvent;
import com.estrada.orders.infrastructure.adapters.persistence.entity.OrderDocument;
import com.estrada.orders.infrastructure.adapters.persistence.entity.OrderOutboxDocument;
import com.estrada.orders.infrastructure.adapters.persistence.mapper.OrderPersistenceMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
@Component
public class OrderCreationMongoAdapter implements OrderCreationPort {
    private final MongoTemplate mongoTemplate;
    private final OrderPersistenceMapper mapper;
    private final ObjectMapper objectMapper;
    //@Value("${orders.kafka.inventory-requests-topic}")//Sale el valor d applciation Yml
    private final String reservationRequestsTopic;

    public OrderCreationMongoAdapter(MongoTemplate mongoTemplate, OrderPersistenceMapper mapper, ObjectMapper objectMapper, @Value("${orders.kafka.inventory-requests-topic}") String reservationRequestsTopic) {
        this.mongoTemplate = mongoTemplate;
        this.mapper = mapper;
        this.objectMapper = objectMapper;
        this.reservationRequestsTopic = reservationRequestsTopic;
    }


    @Override
    @Transactional(transactionManager = "mongoTransactionManager")
    public Order savePendingOrderAndReservation(Order order, ReserveInventoryCommand reservationCommand) {
        InventoryReservationRequestedEvent event = new InventoryReservationRequestedEvent(
                        "RESERVE-" + reservationCommand.orderId(),
                reservationCommand.orderId(),
                reservationCommand.items().stream()
                                .map(item ->
                                        new InventoryReservationRequestedEvent.Item(
                                                item.sku(),
                                                item.quantity()
                                        )
                                )
                                .toList(),
                        Instant.now()
                );

        final String payload;
        try {
            payload = objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(
                    "No se pudo serializar la solicitud de reserva",
                    exception
            );
        }

        OrderDocument orderDocument = mapper.toDocument(order);

        OrderOutboxDocument outboxDocument = new OrderOutboxDocument();
        outboxDocument.setEventId(event.eventId());
        outboxDocument.setTopic(reservationRequestsTopic);
        outboxDocument.setMessageKey(reservationCommand.orderId());
        outboxDocument.setPayload(payload);
        outboxDocument.setStatus("PENDING");
        outboxDocument.setCreatedAt(Instant.now());
        outboxDocument.setNextAttemptAt(Instant.now());
        outboxDocument.setAttempts(0);

        mongoTemplate.insert(orderDocument);
        mongoTemplate.insert(outboxDocument);

        return mapper.toDomain(orderDocument);
    }
}


