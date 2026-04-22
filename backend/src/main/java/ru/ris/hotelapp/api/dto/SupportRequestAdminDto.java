package ru.ris.hotelapp.api.dto;

import ru.ris.hotelapp.domain.model.SupportRequestStatus;

import java.time.Instant;

public record SupportRequestAdminDto(
        Long id,
        Long guestId,
        String guestEmail,
        String roomNumber,
        String subject,
        String message,
        SupportRequestStatus status,
        Instant createdAt
) {
}
