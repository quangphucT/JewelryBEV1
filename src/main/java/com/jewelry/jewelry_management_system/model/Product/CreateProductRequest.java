package com.jewelry.jewelry_management_system.model.Product;

import com.jewelry.jewelry_management_system.entity.for_product.SubImages;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class CreateProductRequest {
    @NotBlank(message = "Name must not be blank!")
    private String name;
    @NotBlank(message = "Description must not be blank!")
    private String description;
    @NotBlank(message = "Main image must not be blank!")
    private String mainImage;
    List<String> subImages;
    private UUID categoryId;
    List<ProductVariantRequest> productVariantRequests;
}
