package com.estrada.inventory.application.dto;

public record ReservationResult(
        String eventId,
        String orderId,
        boolean reserved,
        String reason
) {
}
