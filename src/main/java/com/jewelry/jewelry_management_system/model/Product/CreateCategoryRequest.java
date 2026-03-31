package com.jewelry.jewelry_management_system.model.Product;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateCategoryRequest {
    @NotBlank(message = "Category name must not be blank!")
    private String name;
}
