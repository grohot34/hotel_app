package ru.ris.hotelapp.api.dto;

import ru.ris.hotelapp.domain.model.SupportRequestStatus;

import java.time.Instant;

public record SupportRequestDto(
        Long id,
        String subject,
        String message,
        SupportRequestStatus status,
        String roomNumber,
        Instant createdAt
) {
}
