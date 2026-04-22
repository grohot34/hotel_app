package ru.ris.hotelapp.api.dto;

import jakarta.validation.constraints.Size;

public record UpdateGuestProfileRequest(
        @Size(max = 32) String phone,
        @Size(max = 16) String preferredLocale,
        @Size(max = 1024) String notes,
        /** Номер комнаты как на двери (например 101). Null — не менять поле; пустая строка — сбросить номер. */
        @Size(max = 32) String roomNumber
) {
}
