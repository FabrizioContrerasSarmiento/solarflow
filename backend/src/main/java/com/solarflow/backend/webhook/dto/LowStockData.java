package com.solarflow.backend.webhook.dto;

public class LowStockData {
    private Long productId;
    private String productName;
    private Integer currentStock;
    private Integer minimumStock;
    private Long categoryId;

    public LowStockData() {}

    public LowStockData(Long productId, String productName, Integer currentStock, Integer minimumStock, Long categoryId) {
        this.productId = productId;
        this.productName = productName;
        this.currentStock = currentStock;
        this.minimumStock = minimumStock;
        this.categoryId = categoryId;
    }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public Integer getCurrentStock() { return currentStock; }
    public void setCurrentStock(Integer currentStock) { this.currentStock = currentStock; }

    public Integer getMinimumStock() { return minimumStock; }
    public void setMinimumStock(Integer minimumStock) { this.minimumStock = minimumStock; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
}

