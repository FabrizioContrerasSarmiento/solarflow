package com.solarflow.backend.repository;

import com.solarflow.backend.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByTaxId(String taxId);

    boolean existsByTaxIdAndIdNot(String taxId, Long id);

    @Query("SELECT c FROM Customer c WHERE " +
            "(:active IS NULL OR c.active = :active) AND " +
            "(:search IS NULL OR :search = '' OR " +
            "LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(c.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(c.taxId) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Customer> findAllWithFilters(
            @Param("active") Boolean active,
            @Param("search") String search,
            Pageable pageable);

    @Query("SELECT COUNT(c) FROM Customer c WHERE c.active = true AND c.createdAt >= :startDate AND c.createdAt <= :endDate")
    long countActiveCustomers(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
