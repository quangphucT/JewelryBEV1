package com.jewelry.jewelry_management_system.entity.for_product;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.jewelry.jewelry_management_system.entity.for_authentication.User;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Schema(defaultValue = "false")
    Boolean isDeleted = false;
    @NotBlank(message = "Name must not be blank!")
    @Column(unique = true)
    private String name;
    @NotBlank(message = "Description must not be blank!")
    private String description;
    @NotBlank(message = "Main image must not be blank!")
    private String mainImage;


    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL)
    List<SubImages> subImages;

    @ManyToOne
    @JoinColumn(name = "category_id")
            @JsonIgnore
    Category category;

     @OneToMany(mappedBy = "product", cascade = CascadeType.ALL)

     List<ProductVariant>  productVariants;

     @ManyToOne
     @JoinColumn(name = "user_id")
     @JsonIgnore
     User createdBy;
}
