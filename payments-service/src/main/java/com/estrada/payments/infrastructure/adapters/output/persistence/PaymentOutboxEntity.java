package com.estrada.payments.infrastructure.adapters.output.persistence;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "payment_outbox",
        indexes = {
                @Index(
                        name = "idx_payment_outbox_dispatch",
                        columnList = "status, next_attempt_at, created_at"
                )
        }
)
public class PaymentOutboxEntity {

    @Id
    private UUID id;

    @Column(name = "order_id", nullable = false)
    private String orderId;

    @Column(name = "event_type", nullable = false)
    private String eventType;

    @Column(name = "payload", nullable = false, columnDefinition = "text")
    private String payload;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "attempts", nullable = false)
    private int attempts;

    @Column(name = "next_attempt_at", nullable = false)
    private Instant nextAttemptAt;

    @Column(name = "lease_until")
    private Instant leaseUntil;

    @Column(name = "claim_token")
    private UUID claimToken;

    @Column(name = "last_error", columnDefinition = "text")
    private String lastError;

    protected PaymentOutboxEntity() {
    }

    public PaymentOutboxEntity(
            UUID id,
            String orderId,
            String eventType,
            String payload,
            Instant createdAt
    ) {
        this.id = id;
        this.orderId = orderId;
        this.eventType = eventType;
        this.payload = payload;
        this.createdAt = createdAt;
        this.status = "PENDING";
        this.attempts = 0;
        this.nextAttemptAt = createdAt;
    }

}
