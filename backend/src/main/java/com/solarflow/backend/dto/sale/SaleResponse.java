package com.solarflow.backend.dto.sale;

import com.solarflow.backend.entity.Sale;
import com.solarflow.backend.entity.SaleStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class SaleResponse {

    private Long id;
    private Long customerId;
    private String customerName;
    private Long projectId;
    private String projectName;
    private BigDecimal amount;
    private SaleStatus status;
    private LocalDate saleDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public SaleResponse() {}

    public SaleResponse(Long id, Long customerId, String customerName, Long projectId, String projectName, BigDecimal amount, SaleStatus status, LocalDate saleDate, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.customerId = customerId;
        this.customerName = customerName;
        this.projectId = projectId;
        this.projectName = projectName;
        this.amount = amount;
        this.status = status;
        this.saleDate = saleDate;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static SaleResponse fromEntity(Sale sale) {
        if (sale == null) return null;
        Long custId = sale.getCustomer() != null ? sale.getCustomer().getId() : null;
        String custName = sale.getCustomer() != null ? sale.getCustomer().getName() : null;
        Long projId = sale.getProject() != null ? sale.getProject().getId() : null;
        String projName = sale.getProject() != null ? sale.getProject().getName() : null;

        return new SaleResponse(
                sale.getId(),
                custId,
                custName,
                projId,
                projName,
                sale.getAmount(),
                sale.getStatus(),
                sale.getSaleDate(),
                sale.getCreatedAt(),
                sale.getUpdatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public static class CustomerSummary {
        private Long id;
        private String name;

        public CustomerSummary() {}

        public CustomerSummary(Long id, String name) {
            this.id = id;
            this.name = name;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    public static class ProjectSummary {
        private Long id;
        private String name;

        public ProjectSummary() {}

        public ProjectSummary(Long id, String name) {
            this.id = id;
            this.name = name;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    public CustomerSummary getCustomer() {
        if (this.customerId == null) return null;
        return new CustomerSummary(this.customerId, this.customerName);
    }

    public ProjectSummary getProject() {
        if (this.projectId == null) return null;
        return new ProjectSummary(this.projectId, this.projectName);
    }
}
