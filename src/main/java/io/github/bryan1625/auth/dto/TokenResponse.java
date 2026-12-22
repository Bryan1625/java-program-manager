package io.github.bryan1625.auth.dto;

public record TokenResponse(String token, String tipo, long expiraEnSegundos) {}