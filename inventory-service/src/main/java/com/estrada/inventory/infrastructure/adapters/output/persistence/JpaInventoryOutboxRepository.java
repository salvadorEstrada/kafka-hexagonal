package com.estrada.inventory.infrastructure.adapters.output.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface JpaInventoryOutboxRepository extends JpaRepository<InventoryOutboxEntity, String> {

    List<InventoryOutboxEntity> findTop100ByStatusOrderByCreatedAtAsc(String status);

    @Query(
            value = """
                    SELECT *
                    FROM inventory_outbox
                    WHERE (status = 'PENDING' AND next_attempt_at <= :now)
                       OR (status = 'PROCESSING' AND lease_until <= :now)
                    ORDER BY created_at ASC
                    LIMIT 1
                    FOR UPDATE SKIP LOCKED
                    """,
            nativeQuery = true
    )
    Optional<InventoryOutboxEntity> findNextAvailableForUpdate(
            @Param("now") Instant now
    );

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            UPDATE InventoryOutboxEntity event
            SET event.status = :processing,
                event.claimToken = :claimToken,
                event.leaseUntil = :leaseUntil,
                event.attempts = event.attempts + 1
            WHERE event.eventId = :eventId
              AND (
                    (event.status = :pending
                     AND event.nextAttemptAt <= :now)
                    OR
                    (event.status = :processing
                     AND event.leaseUntil <= :now)
              )
            """)
    int claimEvent(
            @Param("eventId") String eventId,
            @Param("claimToken") String claimToken,
            @Param("leaseUntil") Instant leaseUntil,
            @Param("now") Instant now,
            @Param("pending") InventoryOutboxStatus pending,
            @Param("processing") InventoryOutboxStatus processing
    );

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            UPDATE InventoryOutboxEntity event
            SET event.status = :sent,
                event.sentAt = :sentAt,
                event.claimToken = null,
                event.leaseUntil = null,
                event.lastError = null
            WHERE event.eventId = :eventId
              AND event.status = :processing
              AND event.claimToken = :claimToken
            """)
    int markEventSent(
            @Param("eventId") String eventId,
            @Param("claimToken") String claimToken,
            @Param("sentAt") Instant sentAt,
            @Param("processing") InventoryOutboxStatus processing,
            @Param("sent") InventoryOutboxStatus sent


    );

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            UPDATE InventoryOutboxEntity event
            SET event.status = :pending,
                event.nextAttemptAt = :nextAttemptAt,
                event.lastError = :lastError,
                event.claimToken = null,
                event.leaseUntil = null
            WHERE event.eventId = :eventId
              AND event.status = :processing
              AND event.claimToken = :claimToken
            """)
    int scheduleEventRetry(
            @Param("eventId") String eventId,
            @Param("claimToken") String claimToken,
            @Param("nextAttemptAt") Instant nextAttemptAt,
            @Param("lastError") String lastError,
            @Param("processing") InventoryOutboxStatus processing,
            @Param("pending") InventoryOutboxStatus pending

    );

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            UPDATE InventoryOutboxEntity event
            SET event.status = :failed,
                event.lastError = :lastError,
                event.claimToken = null,
                event.leaseUntil = null
            WHERE event.eventId = :eventId
              AND event.status = :processing
              AND event.claimToken = :claimToken
            """)
    int markEventFailed(
            @Param("eventId") String eventId,
            @Param("claimToken") String claimToken,
            @Param("lastError") String lastError,
            @Param("processing") InventoryOutboxStatus processing,
            @Param("failed") InventoryOutboxStatus failed
    );
}
