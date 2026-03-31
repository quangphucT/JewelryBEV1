package com.jewelry.jewelry_management_system.service.Token;
import com.jewelry.jewelry_management_system.entity.Token.RefreshToken;
import com.jewelry.jewelry_management_system.entity.for_authentication.User;
import com.jewelry.jewelry_management_system.exception.NotFoundException;
import com.jewelry.jewelry_management_system.exception.TokenExpiredException;
import com.jewelry.jewelry_management_system.exception.TokenInValidException;
import com.jewelry.jewelry_management_system.exception.TokenRevokedException;
import com.jewelry.jewelry_management_system.repository.Authentication.AuthenticationRepository;
import com.jewelry.jewelry_management_system.repository.Token.RefreshTokenRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

@Service
public class TokenService {

    @Autowired
    AuthenticationRepository authenticationRepository;

    @Autowired
    RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.secret}")
    private String SECRET_KEY;


    private SecretKey getSignInKey(){
        byte[] keyBytes = Decoders.BASE64.decode(SECRET_KEY);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    @Autowired
    private HttpServletRequest request;

    private String getClientIp() {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0];
    }

    private String getDeviceInfo() {
        return request.getHeader("User-Agent");
    }
    public String generateAccessToken(User user) {
        String accessToken = Jwts.builder()
                .subject(user.getId() +"")
                .claim("role", user.getRole().name())
                .claim("type", "access")
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000*60*15 )) // 1 phút
                .signWith(getSignInKey())
                .compact();
        return accessToken;
    }
    public String generateResetPasswordToken(User user) {
        return Jwts.builder()
                .subject(user.getId().toString())
                .claim("type", "reset")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 15)) // 15 phút
                .signWith(getSignInKey())
                .compact();
    }
    public User verifyResetPasswordToken(String token) {
        Claims claims;

        try {
            claims = Jwts.parser()
                    .verifyWith(getSignInKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            throw new TokenExpiredException("Reset token expired");
        } catch (JwtException e) {
            throw new TokenInValidException("Invalid reset token");
        }

        if (!"reset".equals(claims.get("type", String.class))) {
            throw new TokenInValidException("Invalid token type");
        }

        UUID id = UUID.fromString(claims.getSubject());
        return authenticationRepository.findUserById(id);
    }
    public String generateRefreshToken(User user) {
        String refreshToken = Jwts.builder()
                .subject(user.getId() + "")
                .claim("role", user.getRole().name())
                .claim("deviceInfo", getDeviceInfo())
                .claim("ipAddress", getClientIp())
                .claim("type",  "refresh")
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60))
                .signWith(getSignInKey())
                .compact();

        RefreshToken entity = new RefreshToken();
        entity.setToken(refreshToken);
        entity.setUser(user);
        entity.setCreatedAt(new Date());
        entity.setExpiredAt(new Date(System.currentTimeMillis() + 1000 * 60 * 60));
        entity.setRevoked(false);
        entity.setDeviceInfo(getDeviceInfo());
        entity.setIpAddress( getClientIp() );
        refreshTokenRepository.save(entity);

        return refreshToken;
    }


    public User verifyUserThroughToken(String token) {

        Claims claims;
        try {
            claims = Jwts.parser()
                    .verifyWith(getSignInKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            throw new TokenExpiredException("Access token expired");
        } catch (JwtException e) {
            throw new TokenInValidException("Invalid access token");
        }

        String tokenType = claims.get("type", String.class);

        if (!"access".equals(tokenType)) {
            throw new TokenInValidException("Invalid token type");
        }

        UUID id = UUID.fromString(claims.getSubject());

        return authenticationRepository.findUserById(id);
    }
    public RefreshToken verifyRefreshToken(String refreshToken) {
        Claims claims;
        try {
            claims = Jwts.parser()
                    .verifyWith(getSignInKey())
                    .build()
                    .parseSignedClaims(refreshToken)
                    .getPayload();

        } catch (ExpiredJwtException e) {
            throw new TokenExpiredException("Refresh token expired");
        } catch (JwtException e) {
            throw new TokenInValidException("Invalid refresh token");
        }

        UUID userId   = UUID.fromString(claims.getSubject());

        String deviceInformation = claims.get("deviceInfo",  String.class);

        RefreshToken refreshTokenInDB = refreshTokenRepository.findByUserIdAndDeviceInfoAndToken(userId, deviceInformation, refreshToken).orElseThrow(() -> new NotFoundException("RefreshToken not found!"));


        if(refreshTokenInDB.isRevoked()){
            throw new TokenRevokedException("Refresh token revoked!");
        }

        return refreshTokenInDB;
    }

}
