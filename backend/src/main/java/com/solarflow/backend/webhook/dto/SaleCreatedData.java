package com.solarflow.backend.webhook.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SaleCreatedData {
    private Long saleId;
    private Long customerId;
    private Long projectId;
    private BigDecimal amount;
    private LocalDate saleDate;
    private String status;

    public SaleCreatedData() {}

    public SaleCreatedData(Long saleId, Long customerId, Long projectId, BigDecimal amount, LocalDate saleDate, String status) {
        this.saleId = saleId;
        this.customerId = customerId;
        this.projectId = projectId;
        this.amount = amount;
        this.saleDate = saleDate;
        this.status = status;
    }

    public Long getSaleId() { return saleId; }
    public void setSaleId(Long saleId) { this.saleId = saleId; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public LocalDate getSaleDate() { return saleDate; }
    public void setSaleDate(LocalDate saleDate) { this.saleDate = saleDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

