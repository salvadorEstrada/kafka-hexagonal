package com.estrada.orders.infrastructure.adapters.output.messaging.dto;

import java.time.Instant;

public record InventoryReleaseRequestedEvent(
        String eventId,
        String orderId,
        Instant requestedAt
) {
}
