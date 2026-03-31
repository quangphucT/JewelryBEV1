package com.jewelry.jewelry_management_system.entity.for_product;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.jewelry.jewelry_management_system.entity.for_shopping.CartItem;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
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
public class ProductVariant {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Min(value = 0, message = "Price must be at least 0!")
    private double price;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
            @JsonIgnore
    Product product;

    @OneToOne(mappedBy = "productVariant", cascade = CascadeType.ALL)

    Inventory inventory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "color_id")

    Color color;

    @OneToMany(mappedBy = "productVariant")
            @JsonIgnore
    List<CartItem> cartItems;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "size_id")

    Size size;
}
