package com.jewelry.jewelry_management_system.model.Product;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateSizeRequest {
    @NotNull(message = "Size must not be null")
    private int size;
}
