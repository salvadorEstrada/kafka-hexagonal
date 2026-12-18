package com.estrada.inventory.application.ports.input;

import java.time.Instant;

public interface InitializeInventoryUseCase {
    void execute(String sku, Integer initiaStock);
}
