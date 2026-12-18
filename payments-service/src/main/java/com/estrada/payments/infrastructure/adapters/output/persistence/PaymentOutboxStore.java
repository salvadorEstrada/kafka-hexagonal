package com.estrada.payments.infrastructure.adapters.output.persistence;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Types;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
@Component
public class PaymentOutboxStore {

    private static final String CLAIM_NEXT_SQL = """
            WITH candidate AS (
                SELECT id
                FROM payment_outbox
                WHERE (
                    (status IN ('PENDING', 'RETRY')
                        AND next_attempt_at <= :now)
                    OR
                    (status = 'IN_FLIGHT' AND lease_until <= :now)
                )
                ORDER BY created_at
                FOR UPDATE SKIP LOCKED
                LIMIT 1
            )
             UPDATE payment_outbox AS outbox
                        SET status = 'IN_FLIGHT',
                            claim_token = :claimToken,
                            lease_until = :leaseUntil,
                            attempts = outbox.attempts + 1
                        FROM candidate
                        WHERE outbox.id = candidate.id
                        RETURNING outbox.id,
                                  outbox.order_id,
                                  outbox.event_type,
                                  outbox.payload,
                                  outbox.attempts
                        """;
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public PaymentOutboxStore(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public Optional<ClaimedOutboxEvent> claimNext(Instant now, Instant leaseUntil, UUID claimToken) {
        var parameters = new MapSqlParameterSource()
                .addValue("now", now.atOffset(ZoneOffset.UTC), Types.TIMESTAMP_WITH_TIMEZONE)
                .addValue("leaseUntil", leaseUntil.atOffset(ZoneOffset.UTC), Types.TIMESTAMP_WITH_TIMEZONE)
                .addValue("claimToken", claimToken);

        List<ClaimedOutboxEvent> claimed = jdbcTemplate.query(
                CLAIM_NEXT_SQL,
                parameters,
                (row, rowNumber) -> new ClaimedOutboxEvent(
                        row.getObject("id", UUID.class),
                        row.getString("order_id"),
                        row.getString("event_type"),
                        row.getString("payload"),
                        row.getInt("attempts")
                )
        );

        return claimed.stream().findFirst();
    }

    public boolean markSent(UUID id, UUID claimToken) {
        int updated = jdbcTemplate.update("""
                UPDATE payment_outbox
                SET status = 'SENT',
                    lease_until = NULL,
                    claim_token = NULL,
                    last_error = NULL
                WHERE id = :id
                  AND status = 'IN_FLIGHT'
                  AND claim_token = :claimToken
                """, new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("claimToken", claimToken));

        return updated == 1;
    }

    public boolean scheduleRetry(UUID id, UUID claimToken, Instant nextAttemptAt, String error) {
        var parameters = new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("claimToken", claimToken)
                .addValue(
                        "nextAttemptAt",
                        nextAttemptAt.atOffset(ZoneOffset.UTC),
                        Types.TIMESTAMP_WITH_TIMEZONE
                )
                .addValue("error", error);

        int updated = jdbcTemplate.update("""
                UPDATE payment_outbox
                SET status = 'RETRY',
                    next_attempt_at = :nextAttemptAt,
                    lease_until = NULL,
                    claim_token = NULL,
                    last_error = :error
                WHERE id = :id
                  AND status = 'IN_FLIGHT'
                  AND claim_token = :claimToken
                """, new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("claimToken", claimToken)
                .addValue("nextAttemptAt", nextAttemptAt)
                .addValue("error", error));

        return updated == 1;
    }

}
