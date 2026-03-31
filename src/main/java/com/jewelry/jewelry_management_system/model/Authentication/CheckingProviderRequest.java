package com.jewelry.jewelry_management_system.model.Authentication;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CheckingProviderRequest {
    private String email;
}
