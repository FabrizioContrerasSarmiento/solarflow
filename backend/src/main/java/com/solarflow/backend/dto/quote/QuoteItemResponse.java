package com.solarflow.backend.dto.quote;

import com.solarflow.backend.entity.QuoteItem;
import java.math.BigDecimal;

public class QuoteItemResponse {

    private Long id;
    private Long quoteId;
    private String description;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;

    public QuoteItemResponse() {}

    public QuoteItemResponse(Long id, Long quoteId, String description, Integer quantity, BigDecimal unitPrice, BigDecimal subtotal) {
        this.id = id;
        this.quoteId = quoteId;
        this.description = description;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = subtotal;
    }

    public static QuoteItemResponse fromEntity(QuoteItem item) {
        if (item == null) return null;
        Long qId = item.getQuote() != null ? item.getQuote().getId() : null;
        return new QuoteItemResponse(
                item.getId(),
                qId,
                item.getDescription(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getSubtotal()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getQuoteId() {
        return quoteId;
    }

    public void setQuoteId(Long quoteId) {
        this.quoteId = quoteId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}

