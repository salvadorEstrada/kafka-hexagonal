package com.estrada.orders.application.dto;

import java.util.List;

public record ReserveInventoryCommand(
        String orderId,
        List<ReserveInventoryItem> items
) {
    public ReserveInventoryCommand {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("El ID del pedido es obligatorio");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("La reserva debe contener artículos");
        }

        items = List.copyOf(items);
    }


}
