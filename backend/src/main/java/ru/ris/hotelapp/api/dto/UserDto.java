package ru.ris.hotelapp.api.dto;

public record UserDto(
        Long id,
        String email,
        String fullName,
        String createdAt
) {
}
