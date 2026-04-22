package ru.ris.hotelapp.api.dto;

public record OAuthGoogleExchangeResponse(String accessToken, String tokenType, String email) {
}
