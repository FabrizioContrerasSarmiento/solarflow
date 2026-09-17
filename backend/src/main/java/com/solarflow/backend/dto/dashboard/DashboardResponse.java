package com.solarflow.backend.dto.dashboard;

import java.util.ArrayList;
import java.util.List;

public class DashboardResponse {

    private DashboardSummaryResponse summary;
    private List<RecentSaleResponse> recentSales = new ArrayList<>();
    private List<ProjectStatusSummaryResponse> projectsByStatus = new ArrayList<>();
    private List<SalesPeriodSummaryResponse> salesSummary = new ArrayList<>();

    public DashboardResponse() {}

    public DashboardResponse(DashboardSummaryResponse summary, List<RecentSaleResponse> recentSales, List<ProjectStatusSummaryResponse> projectsByStatus, List<SalesPeriodSummaryResponse> salesSummary) {
        this.summary = summary;
        this.recentSales = recentSales != null ? recentSales : new ArrayList<>();
        this.projectsByStatus = projectsByStatus != null ? projectsByStatus : new ArrayList<>();
        this.salesSummary = salesSummary != null ? salesSummary : new ArrayList<>();
    }

    public DashboardSummaryResponse getSummary() {
        return summary;
    }

    public void setSummary(DashboardSummaryResponse summary) {
        this.summary = summary;
    }

    public List<RecentSaleResponse> getRecentSales() {
        return recentSales;
    }

    public void setRecentSales(List<RecentSaleResponse> recentSales) {
        this.recentSales = recentSales;
    }

    public List<ProjectStatusSummaryResponse> getProjectsByStatus() {
        return projectsByStatus;
    }

    public void setProjectsByStatus(List<ProjectStatusSummaryResponse> projectsByStatus) {
        this.projectsByStatus = projectsByStatus;
    }

    public List<SalesPeriodSummaryResponse> getSalesSummary() {
        return salesSummary;
    }

    public void setSalesSummary(List<SalesPeriodSummaryResponse> salesSummary) {
        this.salesSummary = salesSummary;
    }
}

