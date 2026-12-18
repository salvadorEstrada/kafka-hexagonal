package com.estrada.product.domain.ports.out;

import com.estrada.product.domain.events.ProductCreatedEvent;

public interface ProductEventPublisherPort {
    void publishProductCreatedAsync(ProductCreatedEvent event, Long outboxId);
}
