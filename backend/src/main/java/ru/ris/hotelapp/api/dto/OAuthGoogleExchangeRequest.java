package ru.ris.hotelapp.api.dto;

import jakarta.validation.constraints.NotBlank;

public record OAuthGoogleExchangeRequest(@NotBlank String code) {
}
