package com.solarflow.backend.repository;

import com.solarflow.backend.entity.Sale;
import com.solarflow.backend.entity.SaleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SaleRepository extends JpaRepository<Sale, Long> {

    List<Sale> findByCustomerId(Long customerId);

    @Query("SELECT s FROM Sale s WHERE " +
            "(:customerId IS NULL OR s.customer.id = :customerId) AND " +
            "(:projectId IS NULL OR s.project.id = :projectId) AND " +
            "(:status IS NULL OR s.status = :status)")
    Page<Sale> findAllWithFilters(
            @Param("customerId") Long customerId,
            @Param("projectId") Long projectId,
            @Param("status") SaleStatus status,
            Pageable pageable);
}
