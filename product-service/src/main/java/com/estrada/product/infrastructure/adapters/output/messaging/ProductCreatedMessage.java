package com.estrada.product.infrastructure.adapters.output.messaging;
//VIene desde el dominio y va hacia kafka
public record ProductCreatedMessage
        (
            String id,
            String sku,
            String name,
            String occurredAt
       )
{
}
