package com.solarflow.backend.repository;

import com.solarflow.backend.entity.Payment;
import com.solarflow.backend.entity.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByInvoiceId(Long invoiceId);

    @Query("SELECT COALESCE(SUM(p.amount), 0.00) FROM Payment p WHERE p.status = :status AND p.paymentDate >= :startDate AND p.paymentDate <= :endDate")
    BigDecimal sumPaymentsByStatusAndDateRange(@Param("status") PaymentStatus status,
                                                @Param("startDate") LocalDateTime startDate,
                                                @Param("endDate") LocalDateTime endDate);
}
