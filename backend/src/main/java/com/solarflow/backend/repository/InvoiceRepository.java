package com.solarflow.backend.repository;

import com.solarflow.backend.entity.Invoice;
import com.solarflow.backend.entity.InvoiceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    boolean existsByNumber(String number);

    boolean existsByNumberAndIdNot(String number, Long id);

    @Query("SELECT i FROM Invoice i WHERE " +
            "(:customerId IS NULL OR i.customer.id = :customerId) AND " +
            "(:status IS NULL OR i.status = :status)")
    Page<Invoice> findAllWithFilters(
            @Param("customerId") Long customerId,
            @Param("status") InvoiceStatus status,
            Pageable pageable);

    @Query("SELECT COALESCE(SUM(i.amount - COALESCE((SELECT SUM(p.amount) FROM Payment p WHERE p.invoice = i AND p.status = com.solarflow.backend.entity.PaymentStatus.COMPLETED), 0.00)), 0.00) " +
            "FROM Invoice i WHERE i.status != com.solarflow.backend.entity.InvoiceStatus.CANCELLED " +
            "AND i.status != com.solarflow.backend.entity.InvoiceStatus.PAID " +
            "AND i.issueDate >= :startDate AND i.issueDate <= :endDate")
    BigDecimal sumPendingPayments(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
