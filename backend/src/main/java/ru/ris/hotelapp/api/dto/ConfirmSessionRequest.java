package ru.ris.hotelapp.api.dto;

import jakarta.validation.constraints.NotBlank;

public record ConfirmSessionRequest(
        @NotBlank String sessionId
) {
}
