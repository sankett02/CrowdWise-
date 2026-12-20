package com.pune.crowdprediction.dto;

public record AuthResponse(
        String token,
        String tokenType,
        long expiresInMs,
        String email,
        String fullName,
        String role
) {}
