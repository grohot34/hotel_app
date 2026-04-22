package ru.ris.hotelapp.api.dto;

import jakarta.validation.constraints.Size;

public record UpdateUserProfileRequest(
        @Size(max = 255) String fullName
) {
}
