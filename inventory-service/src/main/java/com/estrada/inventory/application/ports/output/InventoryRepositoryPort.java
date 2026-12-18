package com.estrada.inventory.application.ports.output;

import com.estrada.inventory.application.dto.ReleaseReservedStockCommand;
import com.estrada.inventory.application.dto.ReservationResult;
import com.estrada.inventory.application.dto.ReserveStockCommand;
import com.estrada.inventory.domain.models.Inventory;

public interface InventoryRepositoryPort {
    void save(Inventory inventory);
    boolean existsBySku(String sku);
    ReservationResult reservationAtomically(ReserveStockCommand command);
    void releaseReservationAtomically(ReleaseReservedStockCommand command);
}
