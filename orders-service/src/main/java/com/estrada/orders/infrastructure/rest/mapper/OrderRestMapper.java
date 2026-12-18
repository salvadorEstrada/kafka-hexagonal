package com.estrada.orders.infrastructure.rest.mapper;

import com.estrada.orders.application.dto.CreateOrderCommand;
import com.estrada.orders.application.dto.CreateOrderItemCommand;
import com.estrada.orders.domain.model.Order;
import com.estrada.orders.domain.model.OrderItem;
import com.estrada.orders.infrastructure.rest.dto.OrderItemRequest;
import com.estrada.orders.infrastructure.rest.dto.OrderItemResponse;
import com.estrada.orders.infrastructure.rest.dto.OrderRequest;
import com.estrada.orders.infrastructure.rest.dto.OrderResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderRestMapper {
    CreateOrderCommand toCommand(OrderRequest request);

    CreateOrderItemCommand toCommand(OrderItemRequest request);

    @Mapping(target = "total", expression = "java(order.calculateTotal())")
    @Mapping(target = "currency", expression = "java(order.getCurrency())")
    OrderResponse toResponse(Order order);

    @Mapping(target = "subtotal", expression = "java(item.subtotal())")
    OrderItemResponse toResponse(OrderItem item);

}