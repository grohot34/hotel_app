package ru.ris.hotelapp.api.dto;

public record AdminGuestDto(
        Long id,
        Long userId,
        String email,
        String fullName,
        String phone,
        String roomNumber,
        String preferredLocale
) {
}
