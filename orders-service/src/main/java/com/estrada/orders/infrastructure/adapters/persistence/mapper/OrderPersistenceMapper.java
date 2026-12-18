package com.estrada.orders.infrastructure.adapters.persistence.mapper;

import com.estrada.orders.domain.model.Order;
import com.estrada.orders.domain.model.OrderItem;
import com.estrada.orders.infrastructure.adapters.persistence.entity.OrderDocument;
import com.estrada.orders.infrastructure.adapters.persistence.entity.OrderItemEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderPersistenceMapper {
    // Conversión de Dominio hacia Infraestructura
    OrderDocument toDocument(Order order);
    OrderItemEntity toItemEntity(OrderItem item);

    default Order toDomain(OrderDocument document) {
        if (document == null) {
            throw new IllegalArgumentException("El documento del pedido no puede ser nulo");
        }
        if (document.getOrderItems() == null) {
            throw new IllegalArgumentException(
                    "El documento del pedido no contiene artículos"
            );
        }

        return Order.restore(
                document.getId(),
                document.getOrderNumber(),
                document.getCustomerId(),
                toItemsDomain(document.getOrderItems()),
                document.getStatus(),
                document.getRejectionReason(),
                document.getCreatedAt(),
                document.getUpdatedAt()
        );
    }
    default List<OrderItem> toItemsDomain(List<OrderItemEntity> entities) {
        return entities.stream()
                .map(this::toItemDomain)
                .toList();
    }

    default OrderItem toItemDomain(OrderItemEntity entity) {
        if (entity == null
                || entity.getSku() == null
                || entity.getQuantity() == null
                || entity.getUnitPrice() == null
                || entity.getCurrency() == null) {
            throw new IllegalArgumentException(
                    "El documento contiene un artículo incompleto"
            );
        }
        return new OrderItem(
                entity.getSku(),
                entity.getQuantity(),
                entity.getUnitPrice(),
                entity.getCurrency()
        );
    }

}
