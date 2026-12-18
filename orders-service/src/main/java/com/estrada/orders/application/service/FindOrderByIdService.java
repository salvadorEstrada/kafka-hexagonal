package com.estrada.orders.application.service;

import com.estrada.orders.application.ports.input.FindOrderByIdUseCase;
import com.estrada.orders.application.ports.output.OrderRepositoryPort;
import com.estrada.orders.domain.model.Order;
import com.estrada.orders.domain.model.OrderStatus;

import java.util.Optional;

public class FindOrderByIdService implements FindOrderByIdUseCase {

    private final OrderRepositoryPort orderRepositoryPort;

    public FindOrderByIdService(OrderRepositoryPort orderRepositoryPort) {
        this.orderRepositoryPort = orderRepositoryPort;
    }


    @Override
    public Optional<Order> execute(String orderId) {
        return orderRepositoryPort.findById(orderId);
    }
}
