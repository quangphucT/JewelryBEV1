package com.jewelry.jewelry_management_system.entity.for_shopping;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.jewelry.jewelry_management_system.entity.for_authentication.CustomerProfile;
import jakarta.persistence.*;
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
public class Cart {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @OneToOne
    @JoinColumn(name = "customer_id")
            @JsonIgnore
    CustomerProfile customerProfile;
    @OneToMany(mappedBy = "cart")
            @JsonIgnore
    List<CartItem> cartItems;

}
