package com.estrada.orders.application.ports.input;

import com.estrada.orders.application.dto.InventoryReservationResult;
import com.estrada.orders.domain.model.Order;

public interface HandleInventoryReservationResultUseCase {
    Order execute(InventoryReservationResult result);
}
