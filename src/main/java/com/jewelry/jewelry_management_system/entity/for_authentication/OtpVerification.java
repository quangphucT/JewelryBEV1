package com.jewelry.jewelry_management_system.entity.for_authentication;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class OtpVerification {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    String email;
    String otpCode;
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
    Date expiryTime;
    @Schema(defaultValue = "false")
    Boolean used = false;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    User user;
}
