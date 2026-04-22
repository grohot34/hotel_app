package ru.ris.hotelapp.api.dto;

import java.math.BigDecimal;

public record RoomDto(
        Long id,
        String number,
        Integer floor,
        String type,
        String status,
        BigDecimal basePrice,
        String description
) {
}

