package com.solarflow.backend.webhook.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PaymentRegisteredData {
    private Long paymentId;
    private Long invoiceId;
    private BigDecimal amount;
    private LocalDate paymentDate;
    private String status;

    public PaymentRegisteredData() {}

    public PaymentRegisteredData(Long paymentId, Long invoiceId, BigDecimal amount, LocalDate paymentDate, String status) {
        this.paymentId = paymentId;
        this.invoiceId = invoiceId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.status = status;
    }

    public Long getPaymentId() { return paymentId; }
    public void setPaymentId(Long paymentId) { this.paymentId = paymentId; }

    public Long getInvoiceId() { return invoiceId; }
    public void setInvoiceId(Long invoiceId) { this.invoiceId = invoiceId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

