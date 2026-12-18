package com.estrada.payments.application.dto;

import com.estrada.payments.domain.model.PaymentStatus;

public record PaymentResult(
        String paymentId,
        String orderId,
        PaymentStatus status,
        String failureReason
) {
}
