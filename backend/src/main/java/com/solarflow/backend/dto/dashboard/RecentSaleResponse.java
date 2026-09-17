package com.solarflow.backend.dto.dashboard;

import com.solarflow.backend.entity.Sale;
import com.solarflow.backend.entity.SaleStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class RecentSaleResponse {

    private Long id;
    private Long customerId;
    private String customerName;
    private BigDecimal amount;
    private SaleStatus status;
    private LocalDateTime saleDate;

    public RecentSaleResponse() {}

    public RecentSaleResponse(Long id, Long customerId, String customerName, BigDecimal amount, SaleStatus status, LocalDateTime saleDate) {
        this.id = id;
        this.customerId = customerId;
        this.customerName = customerName;
        this.amount = amount != null ? amount.setScale(2, java.math.RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2);
        this.status = status;
        this.saleDate = saleDate;
    }

    public static RecentSaleResponse fromEntity(Sale sale) {
        if (sale == null) return null;
        Long custId = sale.getCustomer() != null ? sale.getCustomer().getId() : null;
        String custName = sale.getCustomer() != null ? sale.getCustomer().getName() : null;

        return new RecentSaleResponse(
                sale.getId(),
                custId,
                custName,
                sale.getAmount(),
                sale.getStatus(),
                sale.getSaleDate()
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

    public LocalDateTime getSaleDate() {
        return saleDate;
    }

    public void setSaleDate(LocalDateTime saleDate) {
        this.saleDate = saleDate;
    }
}

