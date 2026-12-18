package com.estrada.orders.infrastructure.adapters.input.messaging.dto;

import java.time.Instant;

public record PaymentOutcomeEvent(
        String eventId,
        String paymentId,
        String orderId,
        String status,
        String failureReason,
        Instant occurredAt) {
}
