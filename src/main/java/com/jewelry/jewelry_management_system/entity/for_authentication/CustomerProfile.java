package com.jewelry.jewelry_management_system.entity.for_authentication;

import com.jewelry.jewelry_management_system.entity.for_shopping.Cart;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class CustomerProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    Gender gender;

    private String address;
    private String city;
    private String country;
    private String avatarUrl;
    Date dateOfBirth;
    Date createdAt;
    Date updatedAt;

    @OneToOne
    @JoinColumn(name = "user_id")
    User user;
    @OneToOne(mappedBy = "customerProfile")
    Cart cart;
}
