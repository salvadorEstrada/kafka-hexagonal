package com.estrada.payments.domain.model;

import com.estrada.payments.domain.PaymentException;

import java.time.Instant;

public class Payment {
    private final String id;
    private final String orderId;
    private final Money amount;
    private final Instant createdAt;

    private PaymentStatus status;
    private String providerPaymentId;
    private String failureReason;
    private Instant updatedAt;

    private Payment(
            String id,
            String orderId,
            Money amount,
            PaymentStatus status,
            String providerPaymentId,
            String failureReason,
            Instant createdAt,
            Instant updatedAt
    ) {
        requireText(id, "El ID del pago es obligatorio");
        requireText(orderId, "El ID del pedido es obligatorio");

        if (amount == null) {
            throw new IllegalArgumentException("El monto del pago es obligatorio");
        }
        if (status == null) {
            throw new IllegalArgumentException("El estado del pago es obligatorio");
        }
        if (createdAt == null || updatedAt == null || updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("Las fechas del pago no son válidas");
        }
        if ((status == PaymentStatus.PROCESSING || status == PaymentStatus.SUCCEEDED)
                && isBlank(providerPaymentId)) {
            throw new IllegalArgumentException(
                    "Un pago procesado debe tener una referencia del proveedor"
            );
        }
        if (status == PaymentStatus.PENDING && providerPaymentId != null) {
            throw new IllegalArgumentException(
                    "Un pago pendiente no puede tener referencia del proveedor"
            );
        }
        if (status == PaymentStatus.FAILED && isBlank(failureReason)) {
            throw new IllegalArgumentException(
                    "Un pago fallido debe indicar el motivo"
            );
        }
        if (status != PaymentStatus.FAILED && failureReason != null) {
            throw new IllegalArgumentException(
                    "Solo un pago fallido puede tener motivo de fallo"
            );
        }

        this.id = id;
        this.orderId = orderId;
        this.amount = amount;
        this.status = status;
        this.providerPaymentId = providerPaymentId;
        this.failureReason = failureReason;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Payment createPending(
            String id,
            String orderId,
            Money amount,
            Instant createdAt
    ) {
        return new Payment(
                id,
                orderId,
                amount,
                PaymentStatus.PENDING,
                null,
                null,
                createdAt,
                createdAt
        );
    }

    public static Payment restore(
            String id,
            String orderId,
            Money amount,
            PaymentStatus status,
            String providerPaymentId,
            String failureReason,
            Instant createdAt,
            Instant updatedAt
    ) {
        return new Payment(
                id,
                orderId,
                amount,
                status,
                providerPaymentId,
                failureReason,
                createdAt,
                updatedAt
        );
    }

    public void markProcessing(String providerPaymentId, Instant processedAt) {
        requireStatus(PaymentStatus.PENDING);
        requireText(
                providerPaymentId,
                "La referencia del proveedor es obligatoria"
        );
        transitionTo(PaymentStatus.PROCESSING, processedAt);
        this.providerPaymentId = providerPaymentId;
    }

    public void markSucceeded(Instant succeededAt) {
        requireStatus(PaymentStatus.PROCESSING);
        transitionTo(PaymentStatus.SUCCEEDED, succeededAt);
    }

    public void markFailed(String reason, Instant failedAt) {
        if (status != PaymentStatus.PENDING && status != PaymentStatus.PROCESSING) {
            throw new PaymentException(
                    "Solo se puede marcar como fallido un pago pendiente o en proceso"
            );
        }
        requireText(reason, "Se requiere el motivo del fallo");
        transitionTo(PaymentStatus.FAILED, failedAt);
        this.failureReason = reason;
    }

    private void requireStatus(PaymentStatus expectedStatus) {
        if (status != expectedStatus) {
            throw new PaymentException(
                    "Transición de pago no permitida desde el estado " + status
            );
        }
    }

    private void transitionTo(PaymentStatus newStatus, Instant transitionAt) {
        if (transitionAt == null || transitionAt.isBefore(updatedAt)) {
            throw new IllegalArgumentException(
                    "La fecha de transición no puede ser nula "
                            + "ni anterior a la actualización"
            );
        }

        this.status = newStatus;
        this.updatedAt = transitionAt;
    }

    private static void requireText(String value, String message) {
        if (isBlank(value)) {
            throw new IllegalArgumentException(message);
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public String getId() {
        return id;
    }

    public String getOrderId() {
        return orderId;
    }

    public Money getAmount() {
        return amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getProviderPaymentId() {
        return providerPaymentId;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}

