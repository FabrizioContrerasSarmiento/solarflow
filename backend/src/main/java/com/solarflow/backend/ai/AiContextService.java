package com.solarflow.backend.ai;

import com.solarflow.backend.dto.dashboard.DashboardSummaryResponse;
import com.solarflow.backend.dto.dashboard.RecentSaleResponse;
import com.solarflow.backend.dto.dashboard.SalesPeriodSummaryResponse;
import com.solarflow.backend.dto.product.ProductResponse;
import com.solarflow.backend.dto.project.ProjectResponse;
import com.solarflow.backend.entity.ProjectStatus;
import com.solarflow.backend.service.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class AiContextService {

    private final DashboardService dashboardService;
    private final ProjectService projectService;
    private final ProductService productService;

    public AiContextService(DashboardService dashboardService,
                            ProjectService projectService,
                            ProductService productService) {
        this.dashboardService = dashboardService;
        this.projectService = projectService;
        this.productService = productService;
    }

    public Map<String, Object> buildContextForIntent(String intent) {
        Map<String, Object> context = new LinkedHashMap<>();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime firstDayOfMonth = LocalDateTime.of(now.getYear(), now.getMonth(), 1, 0, 0, 0);

        switch (intent) {
            case "ACTIVE_PROJECTS" -> {
                Page<ProjectResponse> page = projectService.getAllProjects(null, null, null, null, PageRequest.of(0, 50));
                List<Map<String, Object>> activeProjects = page.getContent().stream()
                        .filter(p -> p.getStatus() != ProjectStatus.COMPLETED && p.getStatus() != ProjectStatus.CANCELLED)
                        .map(p -> {
                            Map<String, Object> map = new LinkedHashMap<>();
                            map.put("id", p.getId());
                            map.put("name", p.getName());
                            map.put("customerName", p.getCustomerName());
                            map.put("status", p.getStatus());
                            map.put("progress", p.getProgress());
                            map.put("startDate", p.getStartDate());
                            map.put("estimatedEndDate", p.getEstimatedEndDate());
                            return map;
                        }).toList();

                context.put("totalActiveProjectsCount", activeProjects.size());
                context.put("activeProjects", activeProjects);
            }
            case "MONTHLY_SALES" -> {
                DashboardSummaryResponse summary = dashboardService.getSummary(firstDayOfMonth, now);
                List<RecentSaleResponse> sales = dashboardService.getRecentSales(10);
                context.put("monthlyTotalSales", summary.getTotalIncome());
                context.put("recentSalesCount", sales.size());
                context.put("recentSales", sales);
            }
            case "LOW_STOCK" -> {
                Page<ProductResponse> lowStockPage = productService.getProducts(null, null, true, true, PageRequest.of(0, 50));
                List<Map<String, Object>> items = lowStockPage.getContent().stream().map(p -> {
                    Map<String, Object> map = new LinkedHashMap<>();
                    map.put("productId", p.getId());
                    map.put("name", p.getName());
                    map.put("sku", p.getSku());
                    map.put("currentStock", p.getStock());
                    map.put("minimumStock", p.getMinimumStock());
                    return map;
                }).toList();

                context.put("lowStockCount", items.size());
                context.put("lowStockProducts", items);
            }
            case "MONTHLY_EXPENSES" -> {
                DashboardSummaryResponse summary = dashboardService.getSummary(firstDayOfMonth, now);
                context.put("monthlyTotalExpenses", summary.getTotalExpenses());
                context.put("monthlyBalance", summary.getBalance());
            }
            case "DELAYED_PROJECTS" -> {
                Page<ProjectResponse> page = projectService.getAllProjects(null, null, null, null, PageRequest.of(0, 100));
                LocalDate today = LocalDate.now();
                List<Map<String, Object>> delayedProjects = page.getContent().stream()
                        .filter(p -> p.getStatus() != ProjectStatus.COMPLETED && p.getStatus() != ProjectStatus.CANCELLED)
                        .filter(p -> p.getEstimatedEndDate() != null && p.getEstimatedEndDate().isBefore(today))
                        .map(p -> {
                            Map<String, Object> map = new LinkedHashMap<>();
                            map.put("id", p.getId());
                            map.put("name", p.getName());
                            map.put("customerName", p.getCustomerName());
                            map.put("status", p.getStatus());
                            map.put("progress", p.getProgress());
                            map.put("estimatedEndDate", p.getEstimatedEndDate());
                            return map;
                        }).toList();

                context.put("delayedProjectsCount", delayedProjects.size());
                context.put("delayedProjects", delayedProjects);
            }
            case "SALES_SUMMARY" -> {
                DashboardSummaryResponse summary = dashboardService.getSummary(firstDayOfMonth, now);
                List<SalesPeriodSummaryResponse> salesTimeline = dashboardService.getSalesSummary("MONTH", firstDayOfMonth.minusMonths(5), now);
                List<RecentSaleResponse> recentSales = dashboardService.getRecentSales(5);

                context.put("monthlyTotalSales", summary.getTotalIncome());
                context.put("salesTimeline", salesTimeline);
                context.put("recentSales", recentSales);
            }
            case "OPERATIONAL_SUMMARY", "FULL_SUMMARY" -> {
                DashboardSummaryResponse summary = dashboardService.getSummary(firstDayOfMonth, now);
                List<ProjectResponse> allProjects = projectService.getAllProjects(null, null, null, null, PageRequest.of(0, 100)).getContent();

                long delayedCount = allProjects.stream()
                        .filter(p -> p.getStatus() != ProjectStatus.COMPLETED && p.getStatus() != ProjectStatus.CANCELLED)
                        .filter(p -> p.getEstimatedEndDate() != null && p.getEstimatedEndDate().isBefore(LocalDate.now()))
                        .count();

                context.put("totalIncome", summary.getTotalIncome());
                context.put("totalExpenses", summary.getTotalExpenses());
                context.put("balance", summary.getBalance());
                context.put("activeCustomers", summary.getTotalCustomers());
                context.put("activeProjects", summary.getActiveProjects());
                context.put("completedProjects", summary.getCompletedProjects());
                context.put("delayedProjectsCount", delayedCount);
                context.put("lowStockProductsCount", summary.getLowStockProducts());
                context.put("pendingPayments", summary.getPendingPayments());
            }
            default -> {
                context.put("notice", "Consulta general de SolarFlow ERP");
            }
        }

        return context;
    }
}

