package com.estrada.orders.application.ports.output;

import com.estrada.orders.domain.model.Order;
import com.estrada.orders.domain.model.OrderStatus;

import java.util.Optional;

public interface OrderRepositoryPort {
    Order saveOrder(Order order);
    Optional<Order> findById(String orderId);
}
