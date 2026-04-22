package ru.ris.hotelapp.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @Email @NotBlank String email,
        @NotBlank String password,
        @NotBlank String fullName,
        /** Номер комнаты в отеле (как на табличке), например 101 */
        @NotBlank @Size(max = 32) String roomNumber
) {
}
