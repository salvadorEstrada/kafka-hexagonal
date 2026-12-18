package com.estrada.inventory.infrastructure.adapters.output.persistence;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface JpaInventoryReservationRepository extends JpaRepository<InventoryReservationEntity,String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
       select reservation
       from InventoryReservationEntity reservation
       where reservation.orderId = :orderId
       """)
    Optional<InventoryReservationEntity> findByOrderIdForUpdate(
            @Param("orderId") String orderId
    );

}
