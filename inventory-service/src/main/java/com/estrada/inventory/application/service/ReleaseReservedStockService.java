package com.estrada.inventory.application.service;

import com.estrada.inventory.application.dto.ReleaseReservedStockCommand;
import com.estrada.inventory.application.ports.input.ReleaseReservedStockUseCase;
import com.estrada.inventory.application.ports.output.InventoryRepositoryPort;

public class ReleaseReservedStockService implements ReleaseReservedStockUseCase {
    private final InventoryRepositoryPort inventoryRepositoryPort;

    public ReleaseReservedStockService(InventoryRepositoryPort inventoryRepositoryPort) {
        this.inventoryRepositoryPort = inventoryRepositoryPort;
    }


    @Override
    public void execute(ReleaseReservedStockCommand command) {
        inventoryRepositoryPort.releaseReservationAtomically(command);
    }
}
