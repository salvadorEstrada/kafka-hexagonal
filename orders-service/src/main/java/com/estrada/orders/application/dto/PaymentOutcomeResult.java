package com.estrada.orders.application.dto;

public record PaymentOutcomeResult(
        String eventId,
        String orderId,
        boolean succeeded,
        String failureReason)
{
    public PaymentOutcomeResult {
        if (eventId == null || eventId.isBlank()) {
            throw new IllegalArgumentException("El ID del evento es obligatorio");
        }
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("El ID del pedido es obligatorio");
        }
        if (!succeeded && (failureReason == null || failureReason.isBlank())) {
            throw new IllegalArgumentException(
                    "Un pago fallido debe incluir el motivo"
            );
        }
    }
}
