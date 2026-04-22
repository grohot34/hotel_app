package ru.ris.hotelapp.support.paging;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Locale;
import java.util.Set;

public final class AdminPageables {

    private static final int MAX_SIZE = 100;

    private AdminPageables() {
    }

    public static Sort.Direction parseDirection(String raw, Sort.Direction defaultDir) {
        if (raw == null || raw.isBlank()) {
            return defaultDir;
        }
        try {
            return Sort.Direction.fromString(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return defaultDir;
        }
    }

    /**
     * @param allowed поля Sort (в т.ч. вложенные, например guest.user.email)
     */
    public static Pageable build(
            int page,
            int size,
            String sortField,
            String directionRaw,
            String defaultSortField,
            Sort.Direction defaultDirection,
            Set<String> allowed) {
        int p = Math.max(0, page);
        int s = Math.min(MAX_SIZE, Math.max(1, size));
        Sort.Direction dir = parseDirection(directionRaw, defaultDirection);
        String field = defaultSortField;
        if (sortField != null && !sortField.isBlank()) {
            String t = sortField.trim();
            if (allowed.contains(t)) {
                field = t;
            }
        }
        return PageRequest.of(p, s, Sort.by(dir, field));
    }
}
