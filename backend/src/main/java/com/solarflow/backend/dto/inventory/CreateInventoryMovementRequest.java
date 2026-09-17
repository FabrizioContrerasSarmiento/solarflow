package com.solarflow.backend.dto.inventory;

import com.solarflow.backend.entity.InventoryMovementType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class CreateInventoryMovementRequest {

    @NotNull(message = "Product ID is required")
    private Long productId;

    @NotNull(message = "Quantity is required")
    private Integer quantity;

    @NotNull(message = "Movement type is required")
    private InventoryMovementType type;

    private Long projectId;

    private String reason;

    private LocalDateTime movementDate;

    public CreateInventoryMovementRequest() {}

    public CreateInventoryMovementRequest(Long productId, Integer quantity, InventoryMovementType type, Long projectId, String reason) {
        this.productId = productId;
        this.quantity = quantity;
        this.type = type;
        this.projectId = projectId;
        this.reason = reason;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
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

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getMovementDate() {
        return movementDate;
    }

    public void setMovementDate(LocalDateTime movementDate) {
        this.movementDate = movementDate;
    }
}

