package com.estrada.inventory.infrastructure.adapters.input.messaging;

public record ProductCreatedMessageDTO(
        String id,
        String sku,
        String name,
        Integer initialStock,
        String occurredAt
) {
}
