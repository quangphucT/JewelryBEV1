package com.jewelry.jewelry_management_system.model.Authentication;

import com.jewelry.jewelry_management_system.entity.for_authentication.Role;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import lombok.*;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SignUpRequest {

    @NotBlank(message = "Email must not be blank!")
    @Email(message = "Email is invalid!")
    @Column(unique = true)
    private String email;

    @Pattern(regexp = "^(0|\\+84)(3[2-9]|5[689]|7[06-9]|8[1-9]|9[0-9])[0-9]{7}$", message = "Phone is invalid!")
    @Column(unique = true, nullable = true)
    private String phone;

    @NotBlank(message = "FullName must not be blank!")
    private String fullName;

    @NotBlank(message = "Password must not be blank!")
    @Pattern(
            regexp = "^(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&]).{6,}$",
            message = "Password must be at least 6 characters, include 1 uppercase letter, 1 number and 1 special character!"
    )
    private String password;

    @Enumerated(EnumType.STRING)
    Role role;
}
