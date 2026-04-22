package ru.ris.hotelapp.api.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Обёртка для списков админки: пагинация + метаданные (без утечки типов Spring в JSON).
 */
public record PagedResponse<T>(
        List<T> content,
        long totalElements,
        int totalPages,
        int page,
        int size,
        boolean first,
        boolean last
) {
    public static <T> PagedResponse<T> from(Page<T> page) {
        return new PagedResponse<>(
                page.getContent(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.getNumber(),
                page.getSize(),
                page.isFirst(),
                page.isLast()
        );
    }
}
