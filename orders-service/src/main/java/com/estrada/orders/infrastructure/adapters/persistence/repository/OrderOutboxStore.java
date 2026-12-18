package com.estrada.orders.infrastructure.adapters.persistence.repository;

import com.estrada.orders.infrastructure.adapters.persistence.entity.OrderOutboxDocument;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class OrderOutboxStore {
    private  final MongoTemplate mongoTemplate;

    public OrderOutboxStore(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public OrderOutboxDocument claimNext(
            Instant now,
            Instant leaseUntil,
            String claimToken
    ) {
        Criteria pendingAndDue = new Criteria().andOperator(
                Criteria.where("status").is("PENDING"),
                Criteria.where("nextAttemptAt").lte(now)
        );

        Criteria processingLeaseExpired = new Criteria().andOperator(
                Criteria.where("status").is("PROCESSING"),
                Criteria.where("leaseUntil").lte(now)
        );

        Query query = new Query(new Criteria().orOperator(
                pendingAndDue,
                processingLeaseExpired
        )).with(Sort.by(Sort.Direction.ASC, "createdAt"));

        Update update = new Update()
                .set("status", "PROCESSING")
                .set("leaseUntil", leaseUntil)
                .set("claimToken", claimToken)
                .inc("attempts", 1);

        return mongoTemplate.findAndModify(
                query,
                update,
                FindAndModifyOptions.options().returnNew(true),
                OrderOutboxDocument.class
        );
    }

    public boolean markSent(
            String eventId,
            String claimToken,
            Instant sentAt
    ) {
        Query query = ownedEventQuery(eventId, claimToken);

        Update update = new Update()
                .set("status", "SENT")
                .set("sentAt", sentAt)
                .unset("leaseUntil")
                .unset("claimToken")
                .unset("lastError");

        return mongoTemplate.updateFirst(
                query,
                update,
                OrderOutboxDocument.class
        ).getModifiedCount() == 1;
    }

    public boolean scheduleRetry(
            String eventId,
            String claimToken,
            Instant nextAttemptAt,
            String error
    ) {
        Query query = ownedEventQuery(eventId, claimToken);

        Update update = new Update()
                .set("status", "PENDING")
                .set("nextAttemptAt", nextAttemptAt)
                .set("lastError", shorten(error))
                .unset("leaseUntil")
                .unset("claimToken");

        return mongoTemplate.updateFirst(
                query,
                update,
                OrderOutboxDocument.class
        ).getModifiedCount() == 1;
    }

    private Query ownedEventQuery(String eventId, String claimToken) {
        return Query.query(new Criteria().andOperator(
                Criteria.where("eventId").is(eventId),
                Criteria.where("status").is("PROCESSING"),
                Criteria.where("claimToken").is(claimToken)
        ));
    }

    private String shorten(String error) {
        if (error == null || error.isBlank()) {
            return "Error de publicación sin detalle";
        }

        return error.length() <= 1000 ? error : error.substring(0, 1000);
    }
}
/*findAndModify selecciona y actualiza un solo documento como una operación atómica.
Si dos schedulers intentan reclamar el mismo evento, Mongo solo entregará ese evento a uno; si ese proceso cae, otro puede reclamarlo cuando venza leaseUntil.
 */
