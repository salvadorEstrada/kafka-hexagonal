package com.estrada.inventory.infrastructure.adapters.output.messaging.dto;

import java.time.Instant;

public record InventoryReservationResultEvent(
        String eventId,
        String orderId,
        boolean reserved,
        String reason,
        Instant occurredAt
) {
}
