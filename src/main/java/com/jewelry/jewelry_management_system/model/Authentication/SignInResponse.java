package com.jewelry.jewelry_management_system.model.Authentication;

import com.jewelry.jewelry_management_system.entity.for_authentication.Role;
import lombok.Data;

import java.util.UUID;

@Data
public class SignInResponse {
    private String email;
    private UUID userId;
    private String phone;
    Role role;
}
