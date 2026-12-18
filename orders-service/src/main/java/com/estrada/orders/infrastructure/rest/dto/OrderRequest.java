package com.estrada.orders.infrastructure.rest.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record OrderRequest(
        @NotBlank(message = "EL cliente es obligatorio")
        String customerId,
        @NotEmpty(message = "The order must contain at least one item")
        List<@Valid OrderItemRequest> orderItems
)
{
}
