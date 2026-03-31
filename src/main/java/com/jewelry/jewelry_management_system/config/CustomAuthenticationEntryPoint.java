package com.jewelry.jewelry_management_system.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {



    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException)
            throws IOException {

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");

        String message;

        if (authException instanceof InsufficientAuthenticationException) {
            message = "Authentication required";
        } else {
            message = authException.getMessage();
        }

        String json = String.format("""
    {
        "status": 401,
        "error": "Unauthorized",
        "message": "%s"
    }
    """, message);

        response.getWriter().write(json);
    }
}