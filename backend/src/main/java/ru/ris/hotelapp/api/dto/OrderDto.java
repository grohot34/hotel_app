package ru.ris.hotelapp.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderDto(
        Long id,
        Long guestId,
        Long roomId,
        String status,
        BigDecimal totalAmount,
        Instant createdAt,
        List<OrderItemDto> items
) {
}

