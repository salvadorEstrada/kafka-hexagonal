package com.estrada.orders.application.dto;

import java.util.List;

public record CreateOrderCommand(
        String customerId,
        List<CreateOrderItemCommand> orderItems
)
{
    public CreateOrderCommand{
        if(customerId==null || customerId.isBlank()){
            throw new IllegalArgumentException("El cliente es obligatorio");
        }
        if(orderItems == null || orderItems.isEmpty()){
            throw new IllegalArgumentException("El pedidio debe contener articulos");
        }
        orderItems = List.copyOf(orderItems);
    }
}
