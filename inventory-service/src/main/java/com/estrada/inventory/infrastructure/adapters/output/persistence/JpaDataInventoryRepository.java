package com.estrada.inventory.infrastructure.adapters.output.persistence;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface JpaDataInventoryRepository extends JpaRepository<InventoryEntity, Long> {
    //Optional<InventoryEntity> findBySku(String sku);
    boolean existsBySku(String sku);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<InventoryEntity> findAllBySkuInOrderBySku(Collection<String> skus);
    Optional<InventoryEntity> findBySku(@Param("sku") String sku);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select inventory from InventoryEntity inventory "
            + "where inventory.sku in :skus order by inventory.sku")
    List<InventoryEntity> findAllBySkuForUpdate(
            @Param("skus") Collection<String> skus
    );
}

