package com.solarflow.backend.dto.inventory;

import com.solarflow.backend.entity.InventoryMovement;
import com.solarflow.backend.entity.InventoryMovementType;

import java.time.LocalDateTime;

public class InventoryMovementResponse {

    private Long id;
    private Long productId;
    private String productName;
    private String productSku;
    private Integer quantity;
    private InventoryMovementType type;
    private LocalDateTime movementDate;
    private Long userId;
    private String userName;
    private Long projectId;
    private String projectName;
    private String reason;
    private Integer previousStock;
    private Integer newStock;
    private LocalDateTime createdAt;

    public InventoryMovementResponse() {}

    public InventoryMovementResponse(Long id, Long productId, String productName, String productSku, Integer quantity, InventoryMovementType type, LocalDateTime movementDate, Long userId, String userName, Long projectId, String projectName, String reason, Integer previousStock, Integer newStock, LocalDateTime createdAt) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.productSku = productSku;
        this.quantity = quantity;
        this.type = type;
        this.movementDate = movementDate;
        this.userId = userId;
        this.userName = userName;
        this.projectId = projectId;
        this.projectName = projectName;
        this.reason = reason;
        this.previousStock = previousStock;
        this.newStock = newStock;
        this.createdAt = createdAt;
    }

    public static InventoryMovementResponse fromEntity(InventoryMovement movement) {
        if (movement == null) return null;

        Long pId = movement.getProduct() != null ? movement.getProduct().getId() : null;
        String pName = movement.getProduct() != null ? movement.getProduct().getName() : null;
        String pSku = movement.getProduct() != null ? movement.getProduct().getSku() : null;

        Long uId = movement.getUser() != null ? movement.getUser().getId() : null;
        String uName = movement.getUser() != null ? movement.getUser().getName() : null;

        Long projId = movement.getProject() != null ? movement.getProject().getId() : null;
        String projName = movement.getProject() != null ? movement.getProject().getName() : null;

        return new InventoryMovementResponse(
                movement.getId(),
                pId,
                pName,
                pSku,
                movement.getQuantity(),
                movement.getType(),
                movement.getMovementDate(),
                uId,
                uName,
                projId,
                projName,
                movement.getReason(),
                movement.getPreviousStock(),
                movement.getNewStock(),
                movement.getCreatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public InventoryMovementType getType() {
        return type;
    }

    public void setType(InventoryMovementType type) {
        this.type = type;
    }

    public LocalDateTime getMovementDate() {
        return movementDate;
    }

    public void setMovementDate(LocalDateTime movementDate) {
        this.movementDate = movementDate;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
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

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Integer getPreviousStock() {
        return previousStock;
    }

    public void setPreviousStock(Integer previousStock) {
        this.previousStock = previousStock;
    }

    public Integer getNewStock() {
        return newStock;
    }

    public void setNewStock(Integer newStock) {
        this.newStock = newStock;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

