package com.estrada.orders.infrastructure.adapters.persistence;

import com.estrada.orders.application.ports.output.OrderPaymentRequestPort;
import com.estrada.orders.domain.model.Order;
import com.estrada.orders.infrastructure.adapters.output.messaging.dto.PaymentRequestedEvent;
import com.estrada.orders.infrastructure.adapters.persistence.entity.OrderDocument;
import com.estrada.orders.infrastructure.adapters.persistence.entity.OrderOutboxDocument;
import com.estrada.orders.infrastructure.adapters.persistence.mapper.OrderPersistenceMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
public class OrderPaymentRequestMongoAdapter implements OrderPaymentRequestPort {

    private final MongoTemplate mongoTemplate;
    private final OrderPersistenceMapper mapper;
    private final ObjectMapper objectMapper;
    private final String paymentRequestsTopic;

    public OrderPaymentRequestMongoAdapter(
            MongoTemplate mongoTemplate,
            OrderPersistenceMapper mapper,
            ObjectMapper objectMapper,
            @Value("${orders.kafka.payment-requests-topic}")
            String paymentRequestsTopic
    )
    {
        this.mongoTemplate = mongoTemplate;
        this.mapper = mapper;
        this.objectMapper = objectMapper;
        this.paymentRequestsTopic = paymentRequestsTopic;
    }

    @Override
    @Transactional(transactionManager = "mongoTransactionManager")
    public Order saveOrderAndEnqueuePaymentRequest(Order order) {
            PaymentRequestedEvent event = new PaymentRequestedEvent(
                    order.getId(),
                    order.calculateTotal(),
                    order.getCurrency()
            );

            final String payload;
            try {
                payload = objectMapper.writeValueAsString(event);
            } catch (JsonProcessingException exception) {
                throw new IllegalStateException(
                        "No se pudo serializar la solicitud de pago",
                        exception
                );
            }

            Instant createdAt = order.getUpdatedAt();

            OrderOutboxDocument outbox = new OrderOutboxDocument();
            outbox.setEventId("PAYMENT-" + order.getId());
            outbox.setTopic(paymentRequestsTopic);
            outbox.setMessageKey(order.getId());
            outbox.setPayload(payload);
            outbox.setStatus("PENDING");
            outbox.setCreatedAt(createdAt);
            outbox.setNextAttemptAt(createdAt);
            outbox.setAttempts(0);

            OrderDocument orderDocument = mapper.toDocument(order);

            mongoTemplate.save(orderDocument);
            mongoTemplate.insert(outbox);

            return mapper.toDomain(orderDocument);
    }
}
