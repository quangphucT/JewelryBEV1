package com.jewelry.jewelry_management_system.model.Product;

import jakarta.validation.constraints.Min;
import lombok.Data;

import java.util.UUID;

@Data
public class ProductVariantRequest {
    @Min(value = 0, message = "Price must be at least 0!")
    private double price;
    private UUID colorId;
    private UUID sizeId;
    private int quantity;
}
