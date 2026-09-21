package com.solarflow.backend.dto.sale;

import com.solarflow.backend.entity.SaleStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public class UpdateSaleRequest {

    @NotNull(message = "Customer ID is required")
    private Long customerId;

    private Long projectId;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
    private BigDecimal amount;

    @NotNull(message = "Status is required")
    private SaleStatus status;

    private LocalDate saleDate;

    public UpdateSaleRequest() {}

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    @com.fasterxml.jackson.annotation.JsonProperty("customer")
    public void setCustomer(java.util.Map<String, Object> customer) {
        if (customer != null && customer.get("id") != null) {
            try {
                this.customerId = Long.valueOf(customer.get("id").toString());
            } catch (NumberFormatException ignored) {}
        }
    }

    @com.fasterxml.jackson.annotation.JsonProperty("project")
    public void setProject(java.util.Map<String, Object> project) {
        if (project != null && project.get("id") != null) {
            try {
                this.projectId = Long.valueOf(project.get("id").toString());
            } catch (NumberFormatException ignored) {}
        } else if (project == null) {
            this.projectId = null;
        }
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public SaleStatus getStatus() {
        return status;
    }

    public void setStatus(SaleStatus status) {
        this.status = status;
    }

    public LocalDate getSaleDate() {
        return saleDate;
    }

    public void setSaleDate(LocalDate saleDate) {
        this.saleDate = saleDate;
    }
}

