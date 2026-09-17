package com.solarflow.backend.dto.material;

import com.solarflow.backend.entity.ProjectMaterial;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ProjectMaterialResponse {

    private Long id;
    private Long projectId;
    private Long productId;
    private String productName;
    private String productSku;
    private BigDecimal productPrice;
    private Integer quantity;
    private String notes;
    private LocalDateTime createdAt;

    public ProjectMaterialResponse() {}

    public ProjectMaterialResponse(Long id, Long projectId, Long productId, String productName, String productSku, BigDecimal productPrice, Integer quantity, String notes, LocalDateTime createdAt) {
        this.id = id;
        this.projectId = projectId;
        this.productId = productId;
        this.productName = productName;
        this.productSku = productSku;
        this.productPrice = productPrice;
        this.quantity = quantity;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    public static ProjectMaterialResponse fromEntity(ProjectMaterial pm) {
        if (pm == null) return null;
        Long projId = pm.getProject() != null ? pm.getProject().getId() : null;
        Long prodId = pm.getProduct() != null ? pm.getProduct().getId() : null;
        String prodName = pm.getProduct() != null ? pm.getProduct().getName() : null;
        String prodSku = pm.getProduct() != null ? pm.getProduct().getSku() : null;
        BigDecimal prodPrice = pm.getProduct() != null ? pm.getProduct().getPrice() : null;

        return new ProjectMaterialResponse(
                pm.getId(),
                projId,
                prodId,
                prodName,
                prodSku,
                prodPrice,
                pm.getQuantity(),
                pm.getNotes(),
                pm.getCreatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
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

    public String getProductSku() {
        return productSku;
    }

    public void setProductSku(String productSku) {
        this.productSku = productSku;
    }

    public BigDecimal getProductPrice() {
        return productPrice;
    }

    public void setProductPrice(BigDecimal productPrice) {
        this.productPrice = productPrice;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

