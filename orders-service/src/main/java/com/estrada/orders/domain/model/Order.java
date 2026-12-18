package com.estrada.orders.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

public class Order {
    private final String id;
    private final String orderNumber;
    private final String customerId;
    private final List<OrderItem> orderItems;
    private final Instant createdAt;

    private OrderStatus status;
    private String rejectionReason;
    private Instant updatedAt;

    private Order(
            String id,
            String orderNumber,
            String customerId,
            List<OrderItem> orderItems,
            OrderStatus status,
            String rejectionReason,
            Instant createdAt,
            Instant updatedAt
    ) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El ID del pedido es obligatorio");
        }
        if (orderNumber == null || orderNumber.isBlank()) {
            throw new IllegalArgumentException("El número de pedido es obligatorio");
        }
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("El cliente es obligatorio");
        }
        if (orderItems == null || orderItems.isEmpty()) {
            throw new IllegalArgumentException("El pedido debe contener artículos");
        }
        if (orderItems.stream().anyMatch(item -> item == null)) {
            throw new IllegalArgumentException("Los artículos del pedido no pueden ser nulos");
        }
        if (status == null) {
            throw new IllegalArgumentException("El estado del pedido es obligatorio");
        }
        if (createdAt == null || updatedAt == null) {
            throw new IllegalArgumentException("Las fechas del pedido son obligatorias");
        }
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException(
                    "La actualización no puede ser anterior a la creación"
            );
        }
        if (status == OrderStatus.REJECTED
                && (rejectionReason == null || rejectionReason.isBlank())) {
            throw new IllegalArgumentException(
                    "Un pedido rechazado debe tener un motivo"
            );
        }
        if (status != OrderStatus.REJECTED && rejectionReason != null) {
            throw new IllegalArgumentException(
                    "Solo un pedido rechazado puede tener motivo de rechazo"
            );
        }

        this.id = id;
        this.orderNumber = orderNumber;
        this.customerId = customerId;
        this.orderItems = List.copyOf(orderItems);
        this.status = status;
        this.rejectionReason = rejectionReason;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;

        validateSingleCurrency();
    }

    public static Order createPending(
            String id,
            String orderNumber,
            String customerId,
            List<OrderItem> orderItems,
            Instant createdAt
    ) {
        return new Order(
                id,
                orderNumber,
                customerId,
                orderItems,
                OrderStatus.PENDING,
                null,
                createdAt,
                createdAt
        );
    }

    public static Order restore(
            String id,
            String orderNumber,
            String customerId,
            List<OrderItem> orderItems,
            OrderStatus status,
            String rejectionReason,
            Instant createdAt,
            Instant updatedAt
    ) {
        return new Order(
                id,
                orderNumber,
                customerId,
                orderItems,
                status,
                rejectionReason,
                createdAt,
                updatedAt
        );
    }

    public void markPaymentPending(Instant at) {
        transitionFrom(OrderStatus.PENDING, OrderStatus.PAYMENT_PENDING, at);
    }

    public void confirm(Instant confirmedAt) {
        transitionFrom(OrderStatus.PAYMENT_PENDING, OrderStatus.CONFIRMED, confirmedAt);
    }

    public void reject(String reason, Instant rejectedAt) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Se requiere el motivo del rechazo");
        }
        if (status != OrderStatus.PENDING && status != OrderStatus.PAYMENT_PENDING) {
            throw new IllegalStateException(
                    "Solo se puede rechazar un pedido pendiente o con pago pendiente"
            );
        }

        transitionTo(OrderStatus.REJECTED, reason, rejectedAt);
    }

    private void transitionFrom(
            OrderStatus expectedStatus,
            OrderStatus newStatus,
            Instant transitionAt
    ) {
        if (status != expectedStatus) {
            throw new IllegalStateException(
                    "Transición de pedido no permitida desde el estado " + status
            );
        }
        transitionTo(newStatus, null, transitionAt);
    }

    private void transitionTo(
            OrderStatus newStatus,
            String newRejectionReason,
            Instant transitionAt
    ) {
        if (transitionAt == null || transitionAt.isBefore(updatedAt)) {
            throw new IllegalArgumentException(
                    "La fecha de transición no puede ser nula ni anterior a la actualización"
            );
        }

        this.status = newStatus;
        this.rejectionReason = newRejectionReason;
        this.updatedAt = transitionAt;
    }


    public void cancel(Instant cancelledAt) {
        transitionFromPending(OrderStatus.CANCELLED, null, cancelledAt);
    }

    public BigDecimal calculateTotal() {
        return orderItems.stream()
                .map(OrderItem::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public String getCurrency() {
        return orderItems.getFirst().currency();
    }

    private void transitionFromPending(
            OrderStatus newStatus,
            String newRejectionReason,
            Instant transitionAt
    ) {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException(
                    "La transición solo está permitida para pedidos pendientes"
            );
        }
        if (transitionAt == null || transitionAt.isBefore(updatedAt)) {
            throw new IllegalArgumentException(
                    "La fecha de transición no puede ser nula ni anterior a la última actualización"
            );
        }

        this.status = newStatus;
        this.rejectionReason = newRejectionReason;
        this.updatedAt = transitionAt;
    }

    private void validateSingleCurrency() {
        String orderCurrency = orderItems.getFirst().currency();

        boolean hasDifferentCurrency = orderItems.stream()
                .anyMatch(item -> !orderCurrency.equals(item.currency()));

        if (hasDifferentCurrency) {
            throw new IllegalArgumentException(
                    "Todos los artículos del pedido deben tener la misma moneda"
            );
        }
    }

    public String getId() {
        return id;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public String getCustomerId() {
        return customerId;
    }

    public List<OrderItem> getOrderItems() {
        return orderItems;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

}
