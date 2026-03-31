package com.jewelry.jewelry_management_system.entity.for_authentication;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.jewelry.jewelry_management_system.entity.Token.RefreshToken;
import com.jewelry.jewelry_management_system.entity.for_product.Product;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "accounts")
public class User implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(unique = true)
    private String firebaseUid;

    @Enumerated(EnumType.STRING)
    AuthProvider provider;

    @NotBlank(message = "Email must not be blank!")
    @Email(message = "Email is invalid!")
    @Column(unique = true)
    private String email;

    @NotBlank(message = "Password must not be blank!")
    @Pattern(
            regexp = "^(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&]).{6,}$",
            message = "Password must be at least 6 characters, include 1 uppercase letter, 1 number and 1 special character!"
    )
    private String password;

    @Enumerated(EnumType.STRING)
    Role role;

    @NotBlank(message = "FullName must not be blank!")
    private String fullName;

    @Pattern(regexp = "^(0|\\+84)(3[2-9]|5[689]|7[06-9]|8[1-9]|9[0-9])[0-9]{7}$", message = "Phone is invalid!")
    @Column(unique = true, nullable = true)
    private String phone;


    // quản lý trạng thái
    @Schema(defaultValue = "false")
    Boolean isActive = false;
    @Schema(defaultValue = "false")
    Boolean isVerified = false;

    Date createdAt;
    Date updatedAt;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    CustomerProfile customerProfile;

    @OneToMany(mappedBy = "user",cascade = CascadeType.ALL)
    @JsonIgnore
    List<RefreshToken> refreshTokens;


    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL,  fetch = FetchType.LAZY)
    @JsonIgnore
    List<OtpVerification> otpVerifications;

    @OneToMany(mappedBy = "createdBy")
    List<Product> products;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public String getUsername() {
        return this.email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
