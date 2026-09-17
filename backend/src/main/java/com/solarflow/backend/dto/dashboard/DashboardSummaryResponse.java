package com.solarflow.backend.dto.dashboard;

import java.math.BigDecimal;

public class DashboardSummaryResponse {

    private BigDecimal totalIncome;
    private BigDecimal totalExpenses;
    private BigDecimal balance;
    private long totalCustomers;
    private long activeProjects;
    private long completedProjects;
    private BigDecimal pendingPayments;
    private long lowStockProducts;

    public DashboardSummaryResponse() {
        this.totalIncome = BigDecimal.ZERO.setScale(2);
        this.totalExpenses = BigDecimal.ZERO.setScale(2);
        this.balance = BigDecimal.ZERO.setScale(2);
        this.pendingPayments = BigDecimal.ZERO.setScale(2);
    }

    public DashboardSummaryResponse(BigDecimal totalIncome, BigDecimal totalExpenses, BigDecimal balance, long totalCustomers, long activeProjects, long completedProjects, BigDecimal pendingPayments, long lowStockProducts) {
        this.totalIncome = totalIncome != null ? totalIncome.setScale(2, java.math.RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2);
        this.totalExpenses = totalExpenses != null ? totalExpenses.setScale(2, java.math.RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2);
        this.balance = balance != null ? balance.setScale(2, java.math.RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2);
        this.totalCustomers = totalCustomers;
        this.activeProjects = activeProjects;
        this.completedProjects = completedProjects;
        this.pendingPayments = pendingPayments != null ? pendingPayments.setScale(2, java.math.RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2);
        this.lowStockProducts = lowStockProducts;
    }

    public BigDecimal getTotalIncome() {
        return totalIncome;
    }

    public void setTotalIncome(BigDecimal totalIncome) {
        this.totalIncome = totalIncome;
    }

    public BigDecimal getTotalExpenses() {
        return totalExpenses;
    }

    public void setTotalExpenses(BigDecimal totalExpenses) {
        this.totalExpenses = totalExpenses;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public long getTotalCustomers() {
        return totalCustomers;
    }

    public void setTotalCustomers(long totalCustomers) {
        this.totalCustomers = totalCustomers;
    }

    public long getActiveProjects() {
        return activeProjects;
    }

    public void setActiveProjects(long activeProjects) {
        this.activeProjects = activeProjects;
    }

    public long getCompletedProjects() {
        return completedProjects;
    }

    public void setCompletedProjects(long completedProjects) {
        this.completedProjects = completedProjects;
    }

    public BigDecimal getPendingPayments() {
        return pendingPayments;
    }

    public void setPendingPayments(BigDecimal pendingPayments) {
        this.pendingPayments = pendingPayments;
    }

    public long getLowStockProducts() {
        return lowStockProducts;
    }

    public void setLowStockProducts(long lowStockProducts) {
        this.lowStockProducts = lowStockProducts;
    }
}

