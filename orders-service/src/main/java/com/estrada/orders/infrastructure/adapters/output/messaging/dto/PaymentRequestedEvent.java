package com.estrada.orders.infrastructure.adapters.output.messaging.dto;

import java.math.BigDecimal;

public record PaymentRequestedEvent(
        String orderId,
        BigDecimal amount,
        String currency)
 {
}
