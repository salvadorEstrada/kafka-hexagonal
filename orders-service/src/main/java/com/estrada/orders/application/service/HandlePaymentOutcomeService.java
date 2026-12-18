package com.estrada.orders.application.service;

import com.estrada.orders.application.dto.PaymentOutcomeResult;
import com.estrada.orders.application.ports.input.HandlePaymentOutcomeUseCase;
import com.estrada.orders.application.ports.output.OrderInventoryReleasePort;
import com.estrada.orders.application.ports.output.OrderRepositoryPort;
import com.estrada.orders.domain.model.Order;
import com.estrada.orders.domain.model.OrderStatus;

import java.time.Clock;

public class HandlePaymentOutcomeService implements HandlePaymentOutcomeUseCase {

    private final OrderRepositoryPort orderRepositoryPort;
    private final OrderInventoryReleasePort inventoryReleasePort;

    private final Clock clock;

    public HandlePaymentOutcomeService(OrderRepositoryPort orderRepositoryPort, OrderInventoryReleasePort inventoryReleasePort, Clock clock) {
        this.orderRepositoryPort = orderRepositoryPort;
        this.inventoryReleasePort = inventoryReleasePort;
        this.clock = clock;
    }


    @Override
    public Order execute(PaymentOutcomeResult result) {
        Order order = orderRepositoryPort.findById(result.orderId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe el pedido " + result.orderId()
                ));

        if (result.succeeded() && order.getStatus() == OrderStatus.CONFIRMED) {
            return order;
        }

        if (!result.succeeded() && order.getStatus() == OrderStatus.REJECTED) {
            return order;
        }

        if (order.getStatus() != OrderStatus.PAYMENT_PENDING) {
            throw new IllegalStateException(
                    "No se puede aplicar el resultado del pago al pedido en estado "
                            + order.getStatus()
            );
        }

        if (result.succeeded()) {
            order.confirm(clock.instant());
            return orderRepositoryPort.saveOrder(order);
        }
        order.reject(result.failureReason(), clock.instant());
        return inventoryReleasePort.saveRejectedOrderAndEnqueueInventoryRelease(order);
    }
}
