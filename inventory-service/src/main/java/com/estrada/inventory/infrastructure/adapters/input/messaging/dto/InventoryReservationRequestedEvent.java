package com.estrada.inventory.infrastructure.adapters.input.messaging.dto;

import java.time.Instant;
import java.util.List;

public record InventoryReservationRequestedEvent(
        String eventId,
        String orderId,
        List<Item> items,
        Instant requestedAt
) {
    public record Item(
            String sku,
            long quantity)
    {
    }
}
