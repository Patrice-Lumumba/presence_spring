package be.centrelinguistique.auth.service;

import be.centrelinguistique.auth.dto.*;
import be.centrelinguistique.auth.entity.*;
import be.centrelinguistique.auth.exception.*;
import be.centrelinguistique.auth.repository.*;
import be.centrelinguistique.auth.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UtilisateurAuthRepository authRepo;
    private final RefreshTokenRepository refreshRepo;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Value("${jwt.refresh-expiration-ms}") private long refreshExpirationMs;

    @Transactional
    public TokenResponse register(RegisterRequest req) {
        if (authRepo.existsByEmail(req.email()))
            throw new ConflictException("Email déjà utilisé : " + req.email());

        UtilisateurAuth user = authRepo.save(UtilisateurAuth.builder()
                .email(req.email())
                .passwordHash(passwordEncoder.encode(req.password()))
                .role(req.role())
                .actif(true)
                .build());

        return buildTokenResponse(user);
    }

    @Transactional
    public TokenResponse login(LoginRequest req) {
        UtilisateurAuth user = authRepo.findByEmail(req.email())
                .orElseThrow(() -> new UnauthorizedException("Identifiants invalides."));

        if (!user.isActif())
            throw new UnauthorizedException("Compte désactivé.");

        if (!passwordEncoder.matches(req.password(), user.getPasswordHash()))
            throw new UnauthorizedException("Identifiants invalides.");

        // Révoquer tous les anciens refresh tokens
        refreshRepo.revokeAllByUserId(user.getId());

        return buildTokenResponse(user);
    }

    @Transactional
    public TokenResponse refresh(RefreshRequest req) {
        RefreshToken rt = refreshRepo.findByToken(req.refreshToken())
                .orElseThrow(() -> new UnauthorizedException("Refresh token invalide."));

        if (rt.isRevoked() || rt.getExpireAt().isBefore(OffsetDateTime.now()))
            throw new UnauthorizedException("Refresh token expiré ou révoqué.");

        rt.setRevoked(true);
        refreshRepo.save(rt);

        return buildTokenResponse(rt.getUtilisateur());
    }

    @Transactional
    public void logout(String refreshToken) {
        refreshRepo.findByToken(refreshToken).ifPresent(rt -> {
            rt.setRevoked(true);
            refreshRepo.save(rt);
        });
    }

    public ValidateTokenResponse validateToken(String token) {
        try {
            var claims = jwtService.validateAndExtract(token);
            return new ValidateTokenResponse(true,
                    UUID.fromString(claims.getSubject()),
                    claims.get("role", String.class));
        } catch (Exception e) {
            return new ValidateTokenResponse(false, null, null);
        }
    }

    private TokenResponse buildTokenResponse(UtilisateurAuth user) {
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getRole().name());
        String refreshTokenValue = UUID.randomUUID().toString();

        refreshRepo.save(RefreshToken.builder()
                .utilisateur(user)
                .token(refreshTokenValue)
                .expireAt(OffsetDateTime.now().plusSeconds(refreshExpirationMs / 1000))
                .build());

        return new TokenResponse(accessToken, refreshTokenValue,
                user.getRole().name(), jwtService.getExpirationMs());
    }
}
