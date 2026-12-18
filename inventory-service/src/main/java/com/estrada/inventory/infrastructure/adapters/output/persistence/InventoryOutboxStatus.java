package com.estrada.inventory.infrastructure.adapters.output.persistence;

public enum InventoryOutboxStatus {
    PENDING,
    PROCESSING,
    SENT,
    FAILED
}

