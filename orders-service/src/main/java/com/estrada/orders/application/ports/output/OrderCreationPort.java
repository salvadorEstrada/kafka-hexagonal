package com.estrada.orders.application.ports.output;

import com.estrada.orders.application.dto.ReserveInventoryCommand;
import com.estrada.orders.domain.model.Order;

public interface OrderCreationPort {
    Order  savePendingOrderAndReservation(
            Order order,
            ReserveInventoryCommand reservationCommand
    );
    //Este puerto representa la operación de creación completa. El caso de uso no decide cómo se persiste el evento ni cómo se serializa para Kafka.
}
