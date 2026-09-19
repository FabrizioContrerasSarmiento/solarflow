package com.solarflow.backend.service;

import com.solarflow.backend.dto.dashboard.*;
import com.solarflow.backend.entity.PaymentStatus;
import com.solarflow.backend.entity.ProjectStatus;
import com.solarflow.backend.repository.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final PaymentRepository paymentRepository;
    private final SaleRepository saleRepository;
    private final ExpenseRepository expenseRepository;
    private final CustomerRepository customerRepository;
    private final ProjectRepository projectRepository;
    private final InvoiceRepository invoiceRepository;
    private final ProductRepository productRepository;

    public DashboardService(PaymentRepository paymentRepository,
                            SaleRepository saleRepository,
                            ExpenseRepository expenseRepository,
                            CustomerRepository customerRepository,
                            ProjectRepository projectRepository,
                            InvoiceRepository invoiceRepository,
                            ProductRepository productRepository) {
        this.paymentRepository = paymentRepository;
        this.saleRepository = saleRepository;
        this.expenseRepository = expenseRepository;
        this.customerRepository = customerRepository;
        this.projectRepository = projectRepository;
        this.invoiceRepository = invoiceRepository;
        this.productRepository = productRepository;
    }

    private static final LocalDateTime MIN_DATE = LocalDateTime.of(1970, 1, 1, 0, 0, 0);
    private static final LocalDateTime MAX_DATE = LocalDateTime.of(2099, 12, 31, 23, 59, 59);

    public DashboardSummaryResponse getSummary(LocalDateTime startDate, LocalDateTime endDate) {
        LocalDateTime effectiveStart = startDate != null ? startDate : MIN_DATE;
        LocalDateTime effectiveEnd = endDate != null ? endDate : MAX_DATE;
        LocalDate effectiveStartLocalDate = effectiveStart.toLocalDate();
        LocalDate effectiveEndLocalDate = effectiveEnd.toLocalDate();

        BigDecimal totalPayments = paymentRepository.sumPaymentsByStatusAndDateRange(PaymentStatus.COMPLETED, effectiveStart, effectiveEnd);
        if (totalPayments == null) totalPayments = BigDecimal.ZERO;

        BigDecimal totalIncome;
        if (totalPayments.compareTo(BigDecimal.ZERO) > 0) {
            totalIncome = totalPayments;
        } else {
            BigDecimal totalSales = saleRepository.sumSalesAmount(effectiveStartLocalDate, effectiveEndLocalDate);
            totalIncome = totalSales != null ? totalSales : BigDecimal.ZERO;
        }

        BigDecimal totalExpenses = expenseRepository.sumActiveExpenses(effectiveStartLocalDate, effectiveEndLocalDate);
        if (totalExpenses == null) totalExpenses = BigDecimal.ZERO;

        BigDecimal balance = totalIncome.subtract(totalExpenses);

        long totalCustomers = customerRepository.countActiveCustomers(effectiveStart, effectiveEnd);
        long activeProjects = projectRepository.countActiveProjects(effectiveStart, effectiveEnd);
        long completedProjects = projectRepository.countCompletedProjects(effectiveStart, effectiveEnd);

        BigDecimal pendingPayments = invoiceRepository.sumPendingPayments(effectiveStartLocalDate, effectiveEndLocalDate);
        if (pendingPayments == null) pendingPayments = BigDecimal.ZERO;

        long lowStockProducts = productRepository.countLowStockProducts();

        return new DashboardSummaryResponse(
                totalIncome,
                totalExpenses,
                balance,
                totalCustomers,
                activeProjects,
                completedProjects,
                pendingPayments,
                lowStockProducts
        );
    }

    public List<RecentSaleResponse> getRecentSales(int limit) {
        int maxLimit = Math.min(Math.max(limit, 1), 50);
        Pageable pageable = PageRequest.of(0, maxLimit);
        return saleRepository.findRecentSales(pageable).stream()
                .map(RecentSaleResponse::fromEntity)
                .toList();
    }

    public List<ProjectStatusSummaryResponse> getProjectsByStatus() {
        Map<ProjectStatus, Long> statusCounts = new EnumMap<>(ProjectStatus.class);
        for (ProjectStatus s : ProjectStatus.values()) {
            statusCounts.put(s, 0L);
        }

        List<Object[]> queryResults = projectRepository.countProjectsGroupedByStatus();
        for (Object[] row : queryResults) {
            if (row != null && row.length >= 2 && row[0] instanceof ProjectStatus status && row[1] instanceof Number count) {
                statusCounts.put(status, count.longValue());
            }
        }

        List<ProjectStatusSummaryResponse> responses = new ArrayList<>();
        for (ProjectStatus s : ProjectStatus.values()) {
            responses.add(new ProjectStatusSummaryResponse(s, statusCounts.get(s)));
        }
        return responses;
    }

    public List<SalesPeriodSummaryResponse> getSalesSummary(String period, LocalDateTime startDate, LocalDateTime endDate) {
        LocalDateTime effectiveStart = startDate != null ? startDate : MIN_DATE;
        LocalDateTime effectiveEnd = endDate != null ? endDate : MAX_DATE;

        String dateFormatPattern;
        if ("DAY".equalsIgnoreCase(period)) {
            dateFormatPattern = "YYYY-MM-DD";
        } else if ("YEAR".equalsIgnoreCase(period)) {
            dateFormatPattern = "YYYY";
        } else {
            dateFormatPattern = "YYYY-MM";
        }

        List<Object[]> queryResults = saleRepository.findSalesSummaryByPeriod(dateFormatPattern, effectiveStart.toLocalDate(), effectiveEnd.toLocalDate());
        List<SalesPeriodSummaryResponse> responses = new ArrayList<>();

        for (Object[] row : queryResults) {
            if (row != null && row.length >= 3) {
                String p = row[0] != null ? row[0].toString() : "";
                BigDecimal total = row[1] instanceof Number n ? new BigDecimal(n.toString()) : BigDecimal.ZERO;
                long count = row[2] instanceof Number n ? n.longValue() : 0L;
                responses.add(new SalesPeriodSummaryResponse(p, total, count));
            }
        }

        return responses;
    }

    public DashboardResponse getFullDashboard(LocalDateTime startDate, LocalDateTime endDate, int limit) {
        DashboardSummaryResponse summary = getSummary(startDate, endDate);
        List<RecentSaleResponse> recentSales = getRecentSales(limit);
        List<ProjectStatusSummaryResponse> projectsByStatus = getProjectsByStatus();
        List<SalesPeriodSummaryResponse> salesSummary = getSalesSummary("MONTH", startDate, endDate);

        return new DashboardResponse(summary, recentSales, projectsByStatus, salesSummary);
    }
}
