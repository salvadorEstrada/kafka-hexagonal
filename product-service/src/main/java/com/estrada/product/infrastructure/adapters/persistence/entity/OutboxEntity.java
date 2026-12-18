package com.estrada.product.infrastructure.adapters.persistence.entity;

import com.estrada.product.domain.model.OutboxEvent;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Table(
        name = "outbox",
            indexes = {
            //  ESTO OBLIGA A HIBERNATE A CREAR EL ÍNDICE COMPUESTO AUTOMÁTICAMENTE
            @Index(name = "idx_outbox_status_created", columnList = "status, updated_at, created_at")
    }
)
public class OutboxEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ID secuencial BigInt en MySQL 8
    private Long id;
    @Column(name = "aggregate_type", length = 100, nullable = false)
    private String aggregateType;

    @Column(name = "aggregate_id", length = 100, nullable = false)
    private String aggregateId;

    @Column(name = "event_type", length = 100, nullable = false)
    private String eventType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payload", nullable = false)
    private String payload;

    @Column(name = "status", length = 20, nullable = false)
    private String status;

    @Column(name = "created_at", nullable = false, precision = 6)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false, precision = 6)
    private Instant updatedAt;

    // Eventos de ciclo de vida para automatizar el tiempo
    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }



    // Convertir desde el Record de Dominio hacia la Entidad de BD
    public static OutboxEntity fromDomain(OutboxEvent domain) {
        OutboxEntity entity = new OutboxEntity();
        entity.id = domain.id(); // Será null al insertar nuevos productos
        entity.aggregateType = domain.aggregateType();
        entity.aggregateId = domain.aggregateId();
        entity.eventType = domain.eventType();
        entity.payload = domain.payload();
        entity.status = domain.status();
        entity.createdAt = domain.createdAt();
        entity.setUpdatedAt(domain.createdAt() != null ? domain.createdAt() : Instant.now());
        return entity;
    }

    // Convertir desde la Entidad de BD hacia el Record de Dominio (Para el Scheduler)
    public OutboxEvent toDomain() {
        return new OutboxEvent(
                this.id, // Aquí ya viene el ID generado por MySQL
                this.aggregateType,
                this.aggregateId,
                this.eventType,
                this.payload,
                this.status,
                this.createdAt
        );
    }
}
