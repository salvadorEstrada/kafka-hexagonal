package com.estrada.orders.application.dto;

public record InventoryReservationResult(
        String orderId,
        boolean reserved,
        String reason
) {
    public InventoryReservationResult {
        if( orderId == null || orderId.isBlank()){
            throw new IllegalArgumentException("El ID del pedido es obligatorio");
        }
        if(!reserved && (reason == null || reason.isBlank())){
            throw new IllegalArgumentException("El rechazo de la reserva debe incluir un motico");
        }
    }
}
//El chequeo de estado permite tolerar una respuesta repetida con el mismo resultado. Una respuesta contradictoria para un pedido ya finalizado no se ignora: se reporta como inconsistencia.