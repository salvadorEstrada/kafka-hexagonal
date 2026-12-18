package com.estrada.inventory.application.ports.input;

import com.estrada.inventory.application.dto.ReleaseReservedStockCommand;

public interface ReleaseReservedStockUseCase {
    void execute(ReleaseReservedStockCommand command);
}
