package com.estrada.payments.infrastructure.adapters.input.messaging.dto;

import java.math.BigDecimal;

public record PaymentRequestedEvent(
        String orderId,
        BigDecimal amount,
        String currency) {
}
