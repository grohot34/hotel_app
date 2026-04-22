package ru.ris.hotelapp.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record AdminOrderDto(
        Long id,
        Long guestId,
        String guestEmail,
        Long roomId,
        String roomNumber,
        String status,
        BigDecimal totalAmount,
        Instant createdAt,
        String scheduledFor,
        String externalRef,
        List<OrderItemDto> items
) {
}
