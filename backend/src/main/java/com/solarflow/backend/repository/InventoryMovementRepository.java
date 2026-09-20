package com.solarflow.backend.repository;

import com.solarflow.backend.entity.InventoryMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface InventoryMovementRepository extends JpaRepository<InventoryMovement, Long>, JpaSpecificationExecutor<InventoryMovement> {
    Page<InventoryMovement> findByProductIdOrderByMovementDateDesc(Long productId, Pageable pageable);
    boolean existsByUserId(Long userId);
}

