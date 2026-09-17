package com.solarflow.backend.repository;

import com.solarflow.backend.entity.Sale;
import com.solarflow.backend.entity.SaleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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

    @Query("SELECT s FROM Sale s ORDER BY s.saleDate DESC")
    List<Sale> findRecentSales(Pageable pageable);

    @Query("SELECT COALESCE(SUM(s.amount), 0.00) FROM Sale s WHERE s.status != com.solarflow.backend.entity.SaleStatus.CANCELLED AND s.saleDate >= :startDate AND s.saleDate <= :endDate")
    BigDecimal sumSalesAmount(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query(value = "SELECT to_char(s.sale_date, :dateFormatPattern) AS period, SUM(s.amount) AS total, COUNT(s.id) AS count " +
            "FROM sales s WHERE s.status != 'CANCELLED' " +
            "AND s.sale_date >= :startDate AND s.sale_date <= :endDate " +
            "GROUP BY 1 " +
            "ORDER BY 1 ASC", nativeQuery = true)
    List<Object[]> findSalesSummaryByPeriod(
            @Param("dateFormatPattern") String dateFormatPattern,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
}
