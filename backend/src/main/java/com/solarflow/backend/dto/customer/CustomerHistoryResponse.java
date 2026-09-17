package com.solarflow.backend.dto.customer;

import com.solarflow.backend.dto.project.ProjectResponse;
import com.solarflow.backend.dto.sale.SaleResponse;

import java.math.BigDecimal;
import java.util.List;

public class CustomerHistoryResponse {

    private Long customerId;
    private String customerName;
    private int totalSalesCount;
    private BigDecimal totalSalesAmount;
    private int totalProjectsCount;
    private List<SaleResponse> sales;
    private List<ProjectResponse> projects;

    public CustomerHistoryResponse() {}

    public CustomerHistoryResponse(Long customerId, String customerName, int totalSalesCount, BigDecimal totalSalesAmount, int totalProjectsCount, List<SaleResponse> sales, List<ProjectResponse> projects) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.totalSalesCount = totalSalesCount;
        this.totalSalesAmount = totalSalesAmount;
        this.totalProjectsCount = totalProjectsCount;
        this.sales = sales;
        this.projects = projects;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public int getTotalSalesCount() {
        return totalSalesCount;
    }

    public void setTotalSalesCount(int totalSalesCount) {
        this.totalSalesCount = totalSalesCount;
    }

    public BigDecimal getTotalSalesAmount() {
        return totalSalesAmount;
    }

    public void setTotalSalesAmount(BigDecimal totalSalesAmount) {
        this.totalSalesAmount = totalSalesAmount;
    }

    public int getTotalProjectsCount() {
        return totalProjectsCount;
    }

    public void setTotalProjectsCount(int totalProjectsCount) {
        this.totalProjectsCount = totalProjectsCount;
    }

    public List<SaleResponse> getSales() {
        return sales;
    }

    public void setSales(List<SaleResponse> sales) {
        this.sales = sales;
    }

    public List<ProjectResponse> getProjects() {
        return projects;
    }

    public void setProjects(List<ProjectResponse> projects) {
        this.projects = projects;
    }
}

