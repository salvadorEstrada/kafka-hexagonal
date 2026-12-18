package com.estrada.orders.application.ports.input;

import com.estrada.orders.application.dto.CreateOrderCommand;
import com.estrada.orders.domain.model.Order;
import com.estrada.orders.domain.model.OrderStatus;

public interface CreateOrderUseCase {
   Order execute(CreateOrderCommand command);
}
