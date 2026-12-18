package com.estrada.inventory.application.dto;

import java.util.List;

public record ReserveStockCommand(
        String eventId,
        String orderId,
        List<Item> items
) {
    public ReserveStockCommand {
        if (eventId == null || eventId.isBlank()) {
            throw new IllegalArgumentException("El ID del evento es obligatorio");
        }
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("El ID del pedido es obligatorio");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("La reserva debe incluir artículos");
        }

        items = List.copyOf(items);
    }

    public record Item(String sku, long quantity) {
        public Item {
            if (sku == null || !sku.matches("^[A-Z0-9]{8,12}$")) {
                throw new IllegalArgumentException("El SKU no tiene un formato válido");
            }
            if (quantity <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
            }
        }
    }
}
