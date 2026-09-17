package com.solarflow.backend.dto.quote;

import com.solarflow.backend.entity.Quote;
import com.solarflow.backend.entity.QuoteStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class QuoteResponse {

    private Long id;
    private Long customerId;
    private String customerName;
    private Long projectId;
    private String projectName;
    private LocalDate quoteDate;
    private LocalDate expirationDate;
    private QuoteStatus status;
    private BigDecimal subtotal;
    private BigDecimal total;
    private List<QuoteItemResponse> items;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public QuoteResponse() {}

    public QuoteResponse(Long id, Long customerId, String customerName, Long projectId, String projectName, LocalDate quoteDate, LocalDate expirationDate, QuoteStatus status, BigDecimal subtotal, BigDecimal total, List<QuoteItemResponse> items, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.customerId = customerId;
        this.customerName = customerName;
        this.projectId = projectId;
        this.projectName = projectName;
        this.quoteDate = quoteDate;
        this.expirationDate = expirationDate;
        this.status = status;
        this.subtotal = subtotal;
        this.total = total;
        this.items = items;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static QuoteResponse fromEntity(Quote quote) {
        if (quote == null) return null;
        Long custId = quote.getCustomer() != null ? quote.getCustomer().getId() : null;
        String custName = quote.getCustomer() != null ? quote.getCustomer().getName() : null;
        Long projId = quote.getProject() != null ? quote.getProject().getId() : null;
        String projName = quote.getProject() != null ? quote.getProject().getName() : null;

        List<QuoteItemResponse> itemResponses = quote.getItems() != null ?
                quote.getItems().stream().map(QuoteItemResponse::fromEntity).toList() : List.of();

        return new QuoteResponse(
                quote.getId(),
                custId,
                custName,
                projId,
                projName,
                quote.getQuoteDate(),
                quote.getExpirationDate(),
                quote.getStatus(),
                quote.getSubtotal(),
                quote.getTotal(),
                itemResponses,
                quote.getCreatedAt(),
                quote.getUpdatedAt()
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

    public LocalDate getQuoteDate() {
        return quoteDate;
    }

    public void setQuoteDate(LocalDate quoteDate) {
        this.quoteDate = quoteDate;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(LocalDate expirationDate) {
        this.expirationDate = expirationDate;
    }

    public QuoteStatus getStatus() {
        return status;
    }

    public void setStatus(QuoteStatus status) {
        this.status = status;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public List<QuoteItemResponse> getItems() {
        return items;
    }

    public void setItems(List<QuoteItemResponse> items) {
        this.items = items;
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
}

