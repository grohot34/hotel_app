package ru.ris.hotelapp.api.dto;

import java.math.BigDecimal;

public record ServiceDto(
        Long id,
        String code,
        String name,
        String description,
        String longDescription,
        String category,
        BigDecimal basePrice,
        boolean active
) {
}

