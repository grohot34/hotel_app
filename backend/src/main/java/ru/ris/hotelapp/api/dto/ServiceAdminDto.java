package ru.ris.hotelapp.api.dto;

import java.math.BigDecimal;
import java.time.LocalTime;

public record ServiceAdminDto(
        Long id,
        String code,
        String name,
        String description,
        String longDescription,
        String category,
        BigDecimal basePrice,
        boolean active,
        LocalTime availableFrom,
        LocalTime availableTo
) {
}
