package com.estrada.orders.infrastructure.adapters.persistence;

import com.estrada.orders.application.ports.output.OrderInventoryReleasePort;
import com.estrada.orders.domain.model.Order;
import com.estrada.orders.infrastructure.adapters.output.messaging.dto.InventoryReleaseRequestedEvent;
import com.estrada.orders.infrastructure.adapters.persistence.entity.OrderOutboxDocument;
import com.estrada.orders.infrastructure.adapters.persistence.mapper.OrderPersistenceMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OrderInventoryReleaseMongoAdapter implements OrderInventoryReleasePort {

    private final MongoTemplate mongoTemplate;
    private final OrderPersistenceMapper mapper;
    private final ObjectMapper objectMapper;
    private final String releaseRequestsTopic;

    public OrderInventoryReleaseMongoAdapter(
            MongoTemplate mongoTemplate,
            OrderPersistenceMapper mapper,
            ObjectMapper objectMapper,
            @Value("${orders.kafka.inventory-release-requests-topic}")
            String releaseRequestsTopic
    ) {
        this.mongoTemplate = mongoTemplate;
        this.mapper = mapper;
        this.objectMapper = objectMapper;
        this.releaseRequestsTopic = releaseRequestsTopic;
    }

    @Override
    @Transactional(transactionManager = "mongoTransactionManager")
    public Order saveRejectedOrderAndEnqueueInventoryRelease(Order order) {
        String eventId = "RELEASE-INVENTORY-" + order.getId();
        InventoryReleaseRequestedEvent event = new InventoryReleaseRequestedEvent(
                        eventId,
                        order.getId(),
                        order.getUpdatedAt()
                );

        final String payload;
        try {
            payload = objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(
                    "No se pudo serializar la solicitud de liberación de inventario",
                    exception
            );
        }

        OrderOutboxDocument outbox = new OrderOutboxDocument();
        outbox.setEventId(eventId);
        outbox.setTopic(releaseRequestsTopic);
        outbox.setMessageKey(order.getId());
        outbox.setPayload(payload);
        outbox.setStatus("PENDING");
        outbox.setCreatedAt(event.requestedAt());
        outbox.setNextAttemptAt(event.requestedAt());
        outbox.setAttempts(0);

        var orderDocument = mapper.toDocument(order);
        mongoTemplate.save(orderDocument);
        mongoTemplate.insert(outbox);

        return mapper.toDomain(orderDocument);
    }
}
