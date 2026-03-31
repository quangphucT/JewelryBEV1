package com.jewelry.jewelry_management_system.model.Authentication;

import lombok.Data;

@Data
public class VerifyOtpRequest {
    String email;
    String otpInput;
}
