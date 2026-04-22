package ru.ris.hotelapp.api.dto;

import java.util.List;

public record ClearNotificationsRequest(
        Boolean clearAll,
        List<Long> ids
) {
}
