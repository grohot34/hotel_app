package ru.ris.hotelapp.api.dto;

public record AuthResponse(
        String accessToken,
        String tokenType
) {
}

