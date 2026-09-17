package com.solarflow.backend.repository;

import com.solarflow.backend.entity.Quote;
import com.solarflow.backend.entity.QuoteStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface QuoteRepository extends JpaRepository<Quote, Long> {

    @Query("SELECT q FROM Quote q WHERE " +
            "(:customerId IS NULL OR q.customer.id = :customerId) AND " +
            "(:projectId IS NULL OR q.project.id = :projectId) AND " +
            "(:status IS NULL OR q.status = :status)")
    Page<Quote> findAllWithFilters(
            @Param("customerId") Long customerId,
            @Param("projectId") Long projectId,
            @Param("status") QuoteStatus status,
            Pageable pageable);
}

