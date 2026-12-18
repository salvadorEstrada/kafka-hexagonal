package com.estrada.product.domain.model;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

public record OutboxEvent(
        Long id,               // Nulo al crear, asignado al leer de la BD
        String aggregateType,
        String aggregateId,
        String eventType,
        String payload,
        String status,
        Instant createdAt
) {
    // Constructor de conveniencia para la capa de aplicación (cuando se crea el producto)
    public OutboxEvent(String aggregateType, String aggregateId, String eventType, String payload) {
        this(null, aggregateType, aggregateId, eventType, payload, "PENDING", Instant.now());
    }
}



