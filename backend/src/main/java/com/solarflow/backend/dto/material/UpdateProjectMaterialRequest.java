package com.solarflow.backend.dto.material;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class UpdateProjectMaterialRequest {

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be greater than 0")
    private Integer quantity;

    @Size(max = 250, message = "Notes cannot exceed 250 characters")
    private String notes;

    public UpdateProjectMaterialRequest() {}

    public UpdateProjectMaterialRequest(Integer quantity, String notes) {
        this.quantity = quantity;
        this.notes = notes;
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
}

