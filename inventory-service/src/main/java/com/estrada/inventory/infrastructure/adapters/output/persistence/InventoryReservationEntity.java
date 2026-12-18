package com.estrada.inventory.infrastructure.adapters.output.persistence;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "inventory_reservations",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_inventory_reservation_order",
                columnNames = "order_id"
        )
)

public class InventoryReservationEntity {

    @Id
    @Column(name = "order_id", nullable = false)
    private String orderId;

    @Column(name = "event_id", nullable = false)
    private String eventId;

    @Column(nullable = false)
    private boolean reserved;

    private String reason;

    @ElementCollection
    @CollectionTable(
            name = "inventory_reservation_items",
            joinColumns = @JoinColumn(name = "order_id")
    )
    private List<InventoryReservationItem> items = new ArrayList<>();

    @Column(name = "released", nullable = false)
    private boolean released;



    protected InventoryReservationEntity() {
    }

    public InventoryReservationEntity(
            String orderId,
            String eventId,
            boolean reserved,
            String reason,
            List<InventoryReservationItem> items
    ) {
        this.orderId = orderId;
        this.eventId = eventId;
        this.reserved = reserved;
        this.reason = reason;
        this.items = items == null ? new ArrayList<>() : new ArrayList<>(items);
        this.released = false;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getEventId() {
        return eventId;
    }

    public boolean isReserved() {
        return reserved;
    }

    public String getReason() {
        return reason;
    }
    public List<InventoryReservationItem> getItems() {
        return List.copyOf(items);
    }

    public boolean isReleased() {
        return released;
    }

    public void markReleased() {
        this.released = true;
    }
}
