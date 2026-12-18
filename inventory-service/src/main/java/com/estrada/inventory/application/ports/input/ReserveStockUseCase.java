package com.estrada.inventory.application.ports.input;

import com.estrada.inventory.application.dto.ReservationResult;
import com.estrada.inventory.application.dto.ReserveStockCommand;

public interface ReserveStockUseCase {
    ReservationResult execute(ReserveStockCommand command);
}
