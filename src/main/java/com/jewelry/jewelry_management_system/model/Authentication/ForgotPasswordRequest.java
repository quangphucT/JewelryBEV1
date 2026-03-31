package com.jewelry.jewelry_management_system.model.Authentication;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ForgotPasswordRequest {
    @NotBlank(message = "Email must not be blank!")
    @Email(message = "Email is invalid!")
    @Column(unique = true)
    private String email;
}
