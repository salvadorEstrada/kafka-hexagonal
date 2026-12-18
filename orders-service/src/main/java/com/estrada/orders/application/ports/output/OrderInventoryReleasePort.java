package com.estrada.orders.application.ports.output;

import com.estrada.orders.domain.model.Order;

public interface OrderInventoryReleasePort {
    Order saveRejectedOrderAndEnqueueInventoryRelease(Order order);
}
