package com.estrada.orders.application.ports.output;

import com.estrada.orders.application.dto.ReserveInventoryCommand;

public interface InventoryReservationPort {
    void requestReservation(ReserveInventoryCommand command);
}
