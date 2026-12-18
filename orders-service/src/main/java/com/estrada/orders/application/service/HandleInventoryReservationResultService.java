package com.estrada.orders.application.service;

import com.estrada.orders.application.dto.InventoryReservationResult;
import com.estrada.orders.application.ports.input.HandleInventoryReservationResultUseCase;
import com.estrada.orders.application.ports.output.OrderPaymentRequestPort;
import com.estrada.orders.application.ports.output.OrderRepositoryPort;
import com.estrada.orders.domain.model.Order;
import com.estrada.orders.domain.model.OrderStatus;

import java.time.Clock;

public class HandleInventoryReservationResultService implements HandleInventoryReservationResultUseCase {
    private final OrderRepositoryPort orderRepositoryPort;
    private final OrderPaymentRequestPort orderPaymentRequestPort;
    private final Clock clock;

    public HandleInventoryReservationResultService(OrderRepositoryPort orderRepositoryPort, OrderPaymentRequestPort orderPaymentRequestPort, Clock clock) {
        this.orderRepositoryPort = orderRepositoryPort;
        this.orderPaymentRequestPort = orderPaymentRequestPort;
        this.clock = clock;
    }

    @Override
    public Order execute(InventoryReservationResult result) {
        Order order = orderRepositoryPort.findById(result.orderId())
                .orElseThrow(() -> new IllegalArgumentException("No existe el pedido" + result.orderId()));

        if (result.reserved()) {
            if (order.getStatus() == OrderStatus.PAYMENT_PENDING) {
                return order;
            }
            if (order.getStatus() != OrderStatus.PENDING) {
                throw new IllegalArgumentException("No se puede solicitar pago para un pedido en estado" + order.getStatus());
            }
            order.markPaymentPending(clock.instant());
            return orderPaymentRequestPort.saveOrderAndEnqueuePaymentRequest(order);
        }

        if (order.getStatus() == OrderStatus.REJECTED) {
            return order;
        }
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalArgumentException("No se puede rechazar por inventario un pedido en estado " + order.getStatus());
        }
        order.reject(result.reason(), clock.instant());
        return orderRepositoryPort.saveOrder(order);
    }
}
