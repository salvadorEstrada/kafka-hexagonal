package com.estrada.orders.infrastructure.rest.dto;

import com.estrada.orders.domain.model.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        String id,
        String orderNumber,
        String customerId,
        List<OrderItemResponse> orderItems,
        OrderStatus status,
        BigDecimal total,
        String currency,
        String rejectionReason,
        Instant createdAt,
        Instant updatedAt
     ) {
}
