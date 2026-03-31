package com.jewelry.jewelry_management_system.repository.Authentication;

import com.jewelry.jewelry_management_system.entity.for_authentication.OtpVerification;
import com.jewelry.jewelry_management_system.entity.for_authentication.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OtpVerificationRepository extends JpaRepository<OtpVerification, UUID> {
    OtpVerification findTopByUserOrderByCreatedAtDesc(User user);
}
