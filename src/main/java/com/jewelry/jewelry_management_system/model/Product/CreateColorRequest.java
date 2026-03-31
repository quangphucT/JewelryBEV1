package com.jewelry.jewelry_management_system.model.Product;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateColorRequest {
    @NotBlank(message = "Color must not be blank")
    private String color;
}
