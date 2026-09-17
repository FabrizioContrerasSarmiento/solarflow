package com.solarflow.backend.dto.category;

import jakarta.validation.constraints.NotBlank;

public class UpdateCategoryRequest {

    @NotBlank(message = "Category name is required")
    private String name;

    private String description;

    public UpdateCategoryRequest() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}

