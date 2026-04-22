package ru.ris.hotelapp.notification;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;

/**
 * Событие для Kafka: уведомление гостя о заказе.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderNotificationEvent(
        Long userId,
        String type,
        String message,
        Long orderId,
        Instant occurredAt
) {
}
