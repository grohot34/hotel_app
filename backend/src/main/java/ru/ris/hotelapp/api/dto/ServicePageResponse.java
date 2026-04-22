package ru.ris.hotelapp.api.dto;

import java.util.List;

public record ServicePageResponse(
        List<ServiceDto> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
