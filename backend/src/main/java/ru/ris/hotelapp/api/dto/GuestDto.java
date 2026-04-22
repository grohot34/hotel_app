package ru.ris.hotelapp.api.dto;

public record GuestDto(
        Long id,
        Long userId,
        String phone,
        String preferredLocale,
        String notes,
        Long roomId,
        String roomNumber
) {
}
