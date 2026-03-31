package com.jewelry.jewelry_management_system.model.Authentication;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SignInResponseWithRefreshToken {
    SignInResponse signInResponse;
    private String refreshToken;
    private String accessToken;
}
