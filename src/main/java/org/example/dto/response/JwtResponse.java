package org.example.dto.response;

public record JwtResponse(String token, Long userId, String login, String role) {
}