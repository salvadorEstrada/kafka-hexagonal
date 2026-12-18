package com.estrada.inventory.application.dto;

public record ReleaseReservedStockCommand(String eventId, String orderId) {
    public ReleaseReservedStockCommand {
        if (eventId == null || eventId.isBlank()) {
            throw new IllegalArgumentException("El ID del evento es obligatorio");
        }
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("El ID del pedido es obligatorio");
        }
    }
}
