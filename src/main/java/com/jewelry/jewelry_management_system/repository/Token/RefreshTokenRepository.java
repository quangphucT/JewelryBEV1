package com.jewelry.jewelry_management_system.repository.Token;

import com.jewelry.jewelry_management_system.entity.Token.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
    Optional<RefreshToken> findByUserIdAndDeviceInfoAndToken(UUID userId, String deviceInfo, String token);
    Optional<RefreshToken> findByToken(String token);
}
