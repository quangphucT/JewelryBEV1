package com.jewelry.jewelry_management_system.exception;

import org.springframework.security.core.AuthenticationException;

public class TokenInValidException extends AuthenticationException {
    public TokenInValidException(String message) {
        super(message);
    }
}
