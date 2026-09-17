package com.solarflow.backend.dto.product;

import com.solarflow.backend.entity.Product;

public class StockResponse {

    private Long productId;
    private String productName;
    private String sku;
    private Integer stock;
    private Integer minimumStock;
    private boolean lowStock;
    private boolean active;

    public StockResponse() {}

    public StockResponse(Long productId, String productName, String sku, Integer stock, Integer minimumStock, boolean lowStock, boolean active) {
        this.productId = productId;
        this.productName = productName;
        this.sku = sku;
        this.stock = stock;
        this.minimumStock = minimumStock;
        this.lowStock = lowStock;
        this.active = active;
    }

    public static StockResponse fromEntity(Product product) {
        if (product == null) return null;
        boolean isLow = product.getStock() != null && product.getMinimumStock() != null && product.getStock() <= product.getMinimumStock();
        return new StockResponse(
                product.getId(),
                product.getName(),
                product.getSku(),
                product.getStock(),
                product.getMinimumStock(),
                isLow,
                product.isActive()
        );
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Integer getMinimumStock() {
        return minimumStock;
    }

    public void setMinimumStock(Integer minimumStock) {
        this.minimumStock = minimumStock;
    }

    public boolean isLowStock() {
        return lowStock;
    }

    public void setLowStock(boolean lowStock) {
        this.lowStock = lowStock;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}

