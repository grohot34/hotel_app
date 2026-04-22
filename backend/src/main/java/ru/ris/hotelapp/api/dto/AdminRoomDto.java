package ru.ris.hotelapp.api.dto;

import java.math.BigDecimal;

public record AdminRoomDto(
        Long id,
        String number,
        int floor,
        String type,
        String status,
        BigDecimal basePrice,
        String description
) {
}
