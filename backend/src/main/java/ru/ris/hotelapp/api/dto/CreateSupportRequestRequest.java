package ru.ris.hotelapp.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ru.ris.hotelapp.domain.model.GuestHelpCategory;

public record CreateSupportRequestRequest(
        @NotNull GuestHelpCategory category,
        @Size(max = 1800) String details
) {
}
