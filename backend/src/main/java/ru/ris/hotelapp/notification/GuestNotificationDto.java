package ru.ris.hotelapp.notification;

import java.time.Instant;

public record GuestNotificationDto(
        long id,
        String type,
        String message,
        Long orderId,
        Instant createdAt
) {
}
