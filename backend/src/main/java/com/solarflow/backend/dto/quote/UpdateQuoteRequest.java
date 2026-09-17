package com.solarflow.backend.dto.quote;

import com.solarflow.backend.entity.QuoteStatus;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class UpdateQuoteRequest {

    @NotNull(message = "Customer ID is required")
    private Long customerId;

    private Long projectId;
    private LocalDate quoteDate;
    private LocalDate expirationDate;
    private QuoteStatus status;

    public UpdateQuoteRequest() {}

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
}

