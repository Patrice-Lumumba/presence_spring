package be.centrelinguistique.auth.dto;
public record TokenResponse(String accessToken, String refreshToken, String role, long expiresInMs) {}
