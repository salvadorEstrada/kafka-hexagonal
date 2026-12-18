package com.estrada.inventory.application.service;

import com.estrada.inventory.application.dto.ReservationResult;
import com.estrada.inventory.application.dto.ReserveStockCommand;
import com.estrada.inventory.application.ports.input.ReserveStockUseCase;
import com.estrada.inventory.application.ports.output.InventoryRepositoryPort;

public class ReserveStockService implements ReserveStockUseCase {
    private final InventoryRepositoryPort inventoryRepositoryPort;

    public ReserveStockService(InventoryRepositoryPort inventoryRepositoryPort) {
        this.inventoryRepositoryPort = inventoryRepositoryPort;
    }


    @Override
    public ReservationResult execute(ReserveStockCommand command) {
        return inventoryRepositoryPort.reservationAtomically(command);
    }
}
