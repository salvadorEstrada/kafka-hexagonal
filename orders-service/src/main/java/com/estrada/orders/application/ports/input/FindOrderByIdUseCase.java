package com.estrada.orders.application.ports.input;

import com.estrada.orders.domain.model.Order;
import com.estrada.orders.domain.model.OrderStatus;

import java.util.Optional;

public interface FindOrderByIdUseCase {
  Optional<Order> execute(String id);
}
