package com.estrada.orders.application.service;

import com.estrada.orders.application.dto.CreateOrderCommand;
import com.estrada.orders.application.dto.ProductSnapshot;
import com.estrada.orders.application.dto.ReserveInventoryCommand;
import com.estrada.orders.application.dto.ReserveInventoryItem;
import com.estrada.orders.application.ports.input.CreateOrderUseCase;
import com.estrada.orders.application.ports.output.InventoryReservationPort;
import com.estrada.orders.application.ports.output.OrderCreationPort;
import com.estrada.orders.application.ports.output.OrderRepositoryPort;
import com.estrada.orders.application.ports.output.ProductCatalogPort;
import com.estrada.orders.domain.model.Order;
import com.estrada.orders.domain.model.OrderItem;
import com.estrada.orders.domain.model.OrderStatus;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

public class CreateOrderService implements CreateOrderUseCase{
    private final ProductCatalogPort productCatalogPort;
    private final OrderCreationPort orderCreationPort;
    private final Clock clock;

    public CreateOrderService(
            ProductCatalogPort productCatalogPort,
            OrderCreationPort orderCreationPort,
            Clock clock
    ) {
        this.productCatalogPort = productCatalogPort;
        this.orderCreationPort = orderCreationPort;
        this.clock = clock;
    }

    @Override
    public Order execute(CreateOrderCommand command) {
        List<OrderItem> orderItems = command.orderItems().stream()
                .map(itemCommand -> {
                    ProductSnapshot product = productCatalogPort
                            .findBySku(itemCommand.sku())
                            .orElseThrow(() -> new IllegalArgumentException(
                                    "No existe el producto con SKU "
                                            + itemCommand.sku()
                            ));

                    if (!product.active()) {
                        throw new IllegalArgumentException(
                                "El producto no está activo: "
                                        + itemCommand.sku()
                        );
                    }

                    if (!product.sku().equals(itemCommand.sku())) {
                        throw new IllegalStateException(
                                "Products devolvió un SKU distinto al solicitado"
                        );
                    }

                    return new OrderItem(
                            product.sku(),
                            itemCommand.quantity(),
                            product.priceAmount(),
                            product.priceCurrency()
                    );
                })
                .toList();

        String orderId = UUID.randomUUID().toString();
        String orderNumber = "ORD-" + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();

        Order pendingOrder = Order.createPending(
                orderId,
                orderNumber,
                command.customerId(),
                orderItems,
                clock.instant()
        );

        List<ReserveInventoryItem> reservationItems = orderItems.stream()
                .map(item -> new ReserveInventoryItem(
                        item.sku(),
                        item.quantity()
                ))
                .toList();

        ReserveInventoryCommand reservationCommand =
                new ReserveInventoryCommand(orderId, reservationItems);

        return orderCreationPort.savePendingOrderAndReservation(
                pendingOrder,
                reservationCommand
        );
    }

}
