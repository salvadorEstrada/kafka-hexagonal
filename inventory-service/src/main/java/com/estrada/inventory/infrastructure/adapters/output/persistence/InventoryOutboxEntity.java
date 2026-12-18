package com.estrada.inventory.infrastructure.adapters.output.persistence;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "inventory_outbox")
@Getter
@NoArgsConstructor
public class InventoryOutboxEntity {

    @Id
    @Column(nullable = false, updatable = false)
    private String eventId;

    @Column(nullable = false)
    private String topic;

    @Column(nullable = false)
    private String messageKey;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InventoryOutboxStatus status;

    @Column(nullable = false)
    private Instant createdAt;
    @Column(name = "next_attempt_at",nullable = false)
    private Instant nextAttemptAt;
    @Column(name = "lease_until")
    private Instant leaseUntil;
    @Column(name = "claim_token")
    private String claimToken;

    @Column(nullable = false)
    private int attempts;

    private Instant sentAt;
    private String lastError;

    public InventoryOutboxEntity(
            String eventId,
            String topic,
            String messageKey,
            String payload,
            Instant createdAt
    ) {
        this.eventId = eventId;
        this.topic = topic;
        this.messageKey = messageKey;
        this.payload = payload;
        this.status =InventoryOutboxStatus.PENDING;
        this.createdAt = createdAt;
        this.nextAttemptAt = createdAt;
        this.attempts = 0;
    }
}


