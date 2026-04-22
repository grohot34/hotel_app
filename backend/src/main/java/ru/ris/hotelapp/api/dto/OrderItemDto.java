package ru.ris.hotelapp.api.dto;

import java.math.BigDecimal;

public record OrderItemDto(
        Long serviceId,
        String serviceName,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal totalPrice
) {
}

