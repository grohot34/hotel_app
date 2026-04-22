package ru.ris.hotelapp.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;
import java.util.List;

public record CreateOrderRequest(
        @NotNull Long guestId,
        OffsetDateTime scheduledFor,
        @NotEmpty List<Item> items
) {

    public record Item(
            @NotNull Long serviceId,
            @Min(1) int quantity
    ) {
    }
}
