package com.estrada.product.domain.events;

import java.time.LocalDateTime;

public record ProductCreatedEvent(
        String id,
        String sku,
        String name,
        Integer initialStock,
        LocalDateTime occurredAt
) {
    public ProductCreatedEvent(String id, String sku, String name,Integer initialStock ) {
        this(id, sku, name, initialStock, LocalDateTime.now());
    }
}
