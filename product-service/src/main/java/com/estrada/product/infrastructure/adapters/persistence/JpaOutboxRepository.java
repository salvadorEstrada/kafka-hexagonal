package com.estrada.product.infrastructure.adapters.persistence;

import com.estrada.product.infrastructure.adapters.persistence.entity.OutboxEntity;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface JpaOutboxRepository extends JpaRepository<OutboxEntity, Long> {
   /* @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints({@QueryHint(name = "jakarta.persistence.lock.timeout", value = "-2")}) // SKIP LOCKED en MySQL 8
    @Query("SELECT o FROM OutboxEntity o WHERE o.status in('PENDING', 'FAILED')  ORDER BY o.createdAt ASC")
    List<OutboxEntity> findTopPendingAndFailed(Pageable pageable);*/



    /**
     * Selecciona los registros pendientes o fallidos y los bloquea de inmediato.
     * Si otra réplica (u otro hilo virtual) intenta leerlos, SKIP LOCKED hará
     * que MySQL ignore estas filas bloqueadas y lea las siguientes disponibles.
     */
    @Query(value = """
    SELECT * FROM outbox 
    WHERE (
        status IN ('PENDING', 'FAILED') 
        OR (status = 'PROCESSING' AND updated_at < DATE_SUB(UTC_TIMESTAMP(), INTERVAL 1 MINUTE))
    )
    ORDER BY created_at ASC 
    LIMIT :limit 
    FOR UPDATE SKIP LOCKED
    """, nativeQuery = true)
    List<OutboxEntity> findPendingAndFailedWithLock(@Param("limit") int limit);

    long countByStatus(String status);


    @Modifying
    @Query("""
        UPDATE OutboxEntity o 
        SET o.status = 'PROCESSING', o.updatedAt = CURRENT_TIMESTAMP 
        WHERE o.id IN :ids
    """)
    void updateStatusToProcessingByIds(@Param("ids") List<Long> ids);

    @Modifying
    @Query("""
        UPDATE OutboxEntity o 
        SET o.status = 'FAILED', o.updatedAt = CURRENT_TIMESTAMP 
        WHERE o.id = :id
    """)
    void updateStatusToFailedById(@Param("id") Long id);

    @Query(value = """
    SELECT COUNT(*) FROM outbox
    WHERE status = 'PROCESSING'
      AND updated_at >= DATE_SUB(UTC_TIMESTAMP(), INTERVAL 1 MINUTE)
    """, nativeQuery = true)
    long countRecentProcessingEvents();

}

