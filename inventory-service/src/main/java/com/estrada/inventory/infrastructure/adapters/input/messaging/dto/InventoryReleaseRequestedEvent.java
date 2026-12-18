package com.estrada.inventory.infrastructure.adapters.input.messaging.dto;

import java.time.Instant;

public record InventoryReleaseRequestedEvent(
        String eventId,
        String orderId,
        Instant requestedAt
) {
}
